package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.*;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.ContactoRepository;
import com.ddsi.donaciones.repository.DonanteRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorDonantes {
    private final DonanteRepository donanteRepository;
    private final ContactoRepository contactoRepository;
    private final Mapper mapper;
    private final NotificacionDispatcherService notificacionDispatcherService;
    private final GestorDirecciones gestorDirecciones;

    public GestorDonantes(Mapper mapper, DonanteRepository donanteRepository, ContactoRepository contactoRepository, NotificacionDispatcherService notificacionDispatcherService, GestorDirecciones gestorDirecciones) {
        this.mapper = mapper;
        this.donanteRepository = donanteRepository;
        this.contactoRepository = contactoRepository;
        this.notificacionDispatcherService = notificacionDispatcherService;
        this.gestorDirecciones = gestorDirecciones;
    }

    //GET
    public List<DonanteResponseDTO> getDonantes() {
        return this.obtenerDonantes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<Donante> obtenerDonantes() {
        return new ArrayList<>(donanteRepository.findByActivo(true));
    }

    //GET
    public DonanteResponseDTO getDonante(UUID uuid) {
        return mapper.toDTO(this.obtenerDonante(uuid));
    }

    public Donante obtenerDonante(UUID uuid) {
        return donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new);
    }

    //DELETE
    public DonanteResponseDTO eliminarDonante(UUID uuid) {
        Donante d = this.obtenerDonante(uuid);
        d.setActivo(false);
        Donante eliminado = donanteRepository.save(d);
        return mapper.toDTO(eliminado);
    }

    //POST
    public void registrarDonante(DonanteRequestDTO donante) {
        this.registrarDonanteSinNotificar(donante);
        ArrayList<Contacto> contactosDonante = new ArrayList<>(donante.getMediosDeContacto().stream().map(c -> new Contacto(c.getDireccion(), c.getTipoContacto())).toList());
        contactosDonante.addFirst(new Contacto(donante.getMail(), "mail"));
        notificacionDispatcherService.notificar(contactosDonante, "Bienvenida: Gracias por unirte a la iniciativa");

    }

    @Transactional
    public DonanteResponseDTO registrarDonanteSinNotificar(DonanteRequestDTO dto) {
        if(donanteRepository.existsByMail(dto.getMail())) throw new  DonanteYaExistenteException();
        Donante donante;
        if(dto.getTipo().equals("Humana")) {
            donante = this.toPersonaHumana((PersonaHumanaRequestDTO) dto);
        } else if(dto.getTipo().equals("Juridica")) {
            donante = this.toPersonaJuridica((PersonaJuridicaRequestDTO) dto);
        } else {
            throw new UnprocessableEntityException();
        }
        return mapper.toDTO(donanteRepository.save(donante));
    }

    public PersonaHumana toPersonaHumana(PersonaHumanaRequestDTO dto) {
        ArrayList<Contacto> contactosHumana = new ArrayList<>(dto.getMediosDeContacto().stream().
                map(c -> new Contacto(c.getDireccion(), c.getTipoContacto())).toList());
        Contacto contactoPredeterminado = contactosHumana.stream().filter(c -> c.equals(
                new Contacto(dto.getMedioPredeterminado().getDireccion(), dto.getMedioPredeterminado().getTipoContacto()))).findFirst().
                orElseThrow(UnprocessableEntityException::new);

        return new PersonaHumana(dto.getMail(), dto.getDocumento(), dto.getNombreYApellido(), dto.getEdad(), dto.getGenero(),
                gestorDirecciones.registrarDireccion(dto.getDireccion()), contactoPredeterminado, contactosHumana);
    }

    public PersonaJuridica toPersonaJuridica(PersonaJuridicaRequestDTO dto) {
        return new PersonaJuridica(dto.getMail(), dto.getDocumento(), dto.getRazonSocial(), dto.getTipoPersonaJuridica(), dto.getRubro(),
                dto.getRepresentantes(), dto.getMediosDeContacto().stream().map(c -> new Contacto(c.getDireccion(), c.getTipoContacto())).collect(Collectors.toCollection(ArrayList::new)));
    }

    //PUT
    @Transactional
    public PersonaHumanaResponseDTO actualizarPersonaHumana(UUID id, PersonaHumanaRequestDTO dto) {
        Donante donante = donanteRepository.findById(id).orElseThrow(DonanteNotFoundException::new);
        if(!(donante instanceof PersonaHumana humana)) throw new DonanteNoEsPersonaHumanaException();

        humana.setMail(dto.getMail());
        humana.getDocumento().setNumeroDocumento(dto.getDocumento().getNumeroDocumento());
        humana.getDocumento().setTipoDocumento(dto.getDocumento().getTipoDocumento());
        humana.setNombreYApellido(dto.getNombreYApellido());
        humana.setEdad(dto.getEdad());
        humana.setGenero(dto.getGenero());
        humana.setDireccion(gestorDirecciones.registrarDireccion(dto.getDireccion()));
        humana.setMedioPredeterminado(humana.getMediosDeContacto().stream().filter(c -> c.equals(new Contacto(dto.getMedioPredeterminado().getDireccion(), dto.getMedioPredeterminado().getTipoContacto()))).findFirst().orElseThrow(UnprocessableEntityException::new));
        return mapper.toDTO(donanteRepository.save(humana));
    }

    public PersonaJuridicaResponseDTO actualizarPersonaJuridica(UUID id, PersonaJuridicaRequestDTO dto) {
        Donante donante = donanteRepository.findById(id).orElseThrow(DonanteNotFoundException::new);
        if(!(donante instanceof PersonaJuridica juridica))  throw new DonanteNoEsPersonaJuridicaException();

        //Elimino los representantes que ya no pertenecen al donante
        juridica.getRepresentantes().removeIf(r -> !dto.getRepresentantes().contains(r));

        //Agrego los representantes del DTO
        for(Representante representante : dto.getRepresentantes()) {
            if(!juridica.getRepresentantes().contains(representante)) {
                juridica.agregarRepresentante(representante);
            }
        }

        juridica.setMail(dto.getMail());
        juridica.getDocumento().setNumeroDocumento(dto.getDocumento().getNumeroDocumento());
        juridica.getDocumento().setTipoDocumento(dto.getDocumento().getTipoDocumento());
        juridica.setRazonSocial(dto.getRazonSocial());
        juridica.setTipo(dto.getTipoPersonaJuridica());
        juridica.setRubro(dto.getRubro());
        return mapper.toDTO(donanteRepository.save(juridica));
    }

    //CRUD Contactos
    public List<ContactoResponseDTO> getContactosDonante(UUID uuid){
        return this.obtenerDonante(uuid).getMediosDeContacto().stream().map(mapper::toDTO).toList();
    }

    public Contacto getContacto(Long id){
        return contactoRepository.findById(id).orElseThrow(ContactoNotFoundException::new);
    }

    @Transactional
    public ContactoResponseDTO agregarContactoADonante(UUID id, ContactoRequestDTO dto) {
        Donante d = this.obtenerDonante(id);
        Contacto contacto = new Contacto(dto.getDireccion(), dto.getTipoContacto());
        Contacto guardado = contactoRepository.save(contacto);
        d.agregarContacto(guardado);
        return mapper.toDTO(guardado);
    }

    public ContactoResponseDTO actualizarContacto(Long id, ContactoRequestDTO dto) {
        Contacto guardado =  this.getContacto(id);
        guardado.setDireccion(dto.getDireccion());
        guardado.setTipoContacto(dto.getTipoContacto());
        return mapper.toDTO(contactoRepository.save(guardado));
    }

    public ContactoResponseDTO eliminarContacto(Long id) {
        Contacto guardado =  this.getContacto(id);
        contactoRepository.deleteById(id);
        return mapper.toDTO(guardado);
    }


    //SCHEDULER
    @Scheduled(cron = "0 0 8 * * *")
    public void notificarDonantesInactivos() {
        donanteRepository.buscarDonantesQueNoDonanDesde(LocalDate.now().minusDays(20))
                .forEach( d ->
                    notificacionDispatcherService.notificar(d.getMediosDeContacto(), "No has donado hace tiempo! Considera realiza una donación :)")
                );
    }
}
