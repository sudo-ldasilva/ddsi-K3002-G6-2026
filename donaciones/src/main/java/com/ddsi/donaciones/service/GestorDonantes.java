package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonanteDTO;
import com.ddsi.donaciones.dto.PersonaHumanaDTO;
import com.ddsi.donaciones.dto.PersonaJuridicaDTO;
import com.ddsi.donaciones.errors.*;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.DonanteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorDonantes {
    private final DonanteRepository donanteRepository;
    private final Mapper mapper;
    private final GestorDonaciones gestorDonaciones;

    @Autowired
    public GestorDonantes(Mapper mapper, @Lazy GestorDonaciones gestorDonaciones, DonanteRepository donanteRepository) {
        this.mapper = mapper;
        this.gestorDonaciones = gestorDonaciones;
        this.donanteRepository = donanteRepository;
    }

    //GET
    public List<DonanteDTO> getDonantes() {
        return this.obtenerDonantes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<Donante> obtenerDonantes() {
        return new ArrayList<>(donanteRepository.findAll());
    }

    //GET
    public DonanteDTO getDonante(String mail) {
        return mapper.toDTO(this.obtenerDonante(mail));
    }

    public Donante obtenerDonante(String mail) {
        return donanteRepository.findByMail(mail).orElseThrow(DonanteNotFoundException::new);
    }

    //DELETE
    public DonanteDTO eliminarDonante(String mail) {
        DonanteDTO d = mapper.toDTO(donanteRepository.findByMail(mail).orElse(null));
        donanteRepository.deleteByMail(mail);
        return d;
    }

    //POST
    public void registrarDonante(DonanteDTO donante) {
        this.registrarDonanteSinNotificar(donante);
        NotificacionDispatcherService notificacionDispatcherService = new NotificacionDispatcherService();
        ArrayList<Contacto> contactosDonante = new ArrayList<>(donante.getMediosDeContacto());
        contactosDonante.addFirst(new Contacto(donante.getMail(), "mail"));
        notificacionDispatcherService.notificar(contactosDonante, "Bienvenida: Gracias por unirte a la iniciativa");

    }

    public DonanteDTO registrarDonanteSinNotificar(DonanteDTO dto) {
        if(donanteRepository.existsByMail(dto.getMail())) throw new  DonanteYaExistenteException();
        return mapper.toDTO(donanteRepository.save(mapper.toEntity(dto)));
    }

    //PUT
    public DonanteDTO actualizarDonante(String mail, DonanteDTO dto) {
        if(dto.getTipo().equals("Humana")){
            return this.actualizarPersonaHumana(mail, (PersonaHumanaDTO) dto);
        }
        return this.actualizarPersonaJuridica(mail, (PersonaJuridicaDTO) dto);
    }

    public PersonaHumanaDTO actualizarPersonaHumana(String mail ,PersonaHumanaDTO dto) {
        Donante donante = donanteRepository.findByMail(mail).orElseThrow(DonanteNotFoundException::new);
        if(!(donante instanceof PersonaHumana humana)) throw new DonanteNoEsPersonaHumanaException();

        //Eliminos los contactos que ya no pertenecen al donante
        humana.getMediosDeContacto().removeIf(c -> !dto.getMediosDeContacto().contains(c));

        //Agrego los contactos del DTO
        for(Contacto contacto : dto.getMediosDeContacto()) {
            if(!humana.getMediosDeContacto().contains(contacto)) {
                humana.agregarContacto(contacto);
            }
        }

        if(dto.getMail() != null) humana.setMail(dto.getMail());
        humana.getDocumento().setNumeroDocumento(dto.getDocumento().getNumeroDocumento());
        humana.getDocumento().setTipoDocumento(dto.getDocumento().getTipoDocumento());
        humana.setNombreYApellido(dto.getNombreYApellido());
        humana.setEdad(dto.getEdad());
        humana.setGenero(dto.getGenero());
        humana.setDireccion(mapper.toEntity(dto.getDireccion()));
        humana.setMedioPredeterminado(humana.getMediosDeContacto().stream().filter(c -> c.equals(dto.getMedioPredeterminado())).findFirst().orElseThrow(UnprocessableEntityException::new));
        return mapper.toDTO(donanteRepository.save(humana));
    }

    public PersonaJuridicaDTO actualizarPersonaJuridica(String mail, PersonaJuridicaDTO dto) {
        Donante donante = donanteRepository.findByMail(mail).orElseThrow(DonanteNotFoundException::new);
        if(!(donante instanceof PersonaJuridica juridica))  throw new DonanteNoEsPersonaJuridicaException();


        //Elimino los contactos que ya no pertenecen al donante
        juridica.getMediosDeContacto().removeIf(c -> !dto.getMediosDeContacto().contains(c));

        //Agrego los contactos del DTO
        for(Contacto contacto : dto.getMediosDeContacto()) {
            if(!juridica.getMediosDeContacto().contains(contacto)) {
                juridica.agregarContacto(contacto);
            }
        }

        //Elimino los representantes que ya no pertenecen al donante
        juridica.getRepresentantes().removeIf(r -> !dto.getRepresentantes().contains(r));

        //Agrego los representantes del DTO
        for(Representante representante : dto.getRepresentantes()) {
            if(!juridica.getRepresentantes().contains(representante)) {
                juridica.agregarRepresentante(representante);
            }
        }

        if(dto.getMail() != null) juridica.setMail(dto.getMail());
        juridica.getDocumento().setNumeroDocumento(dto.getDocumento().getNumeroDocumento());
        juridica.getDocumento().setTipoDocumento(dto.getDocumento().getTipoDocumento());
        juridica.setRazonSocial(dto.getRazonSocial());
        juridica.setTipo(dto.getTipoPersonaJuridica());
        juridica.setRubro(dto.getRubro());
        return mapper.toDTO(donanteRepository.save(juridica));
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void notificarDonantesInactivos() {
        // TODO SQL hacé tu magia acá
        donanteRepository.findAll().stream().filter(d -> gestorDonaciones.getDonacionesByDonante(d)
                            .stream()
                            .max(Comparator.comparing(Donacion::getFecha))
                            .map(donacion -> ChronoUnit.DAYS.between(donacion.getFecha(), LocalDate.now()) >= 20)
                            .orElse(false) // si no tiene donaciones
                )
                .forEach( d -> {
                    NotificacionDispatcherService notif = new NotificacionDispatcherService();
                    notif.notificar(d.getMediosDeContacto(), "No has donado hace tiempo! Considera realiza una donación :)");
                });
    }

    public List<DonacionIndependienteDTO> getDonacionesIndependientesPorMail(String mail) {
        return gestorDonaciones.getDonacionesIndependientes().stream().filter(d -> d.getMailDonante().equalsIgnoreCase(mail)).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<Contacto> getContactosPorDonante(String mail) {
        return this.obtenerDonante(mail).getMediosDeContacto();
    }

    public List<Contacto> agregarContactoADonante(String mail, Contacto contacto) {
        Donante donante = this.obtenerDonante(mail);
        donante.agregarContacto(contacto);
        return donante.getMediosDeContacto();
    }

    public void dropDonantes() {
        donanteRepository.deleteAll();
    }
}
