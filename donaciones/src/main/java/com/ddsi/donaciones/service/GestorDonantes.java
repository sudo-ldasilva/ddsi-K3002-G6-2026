package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.*;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.ContactoRepository;
import com.ddsi.donaciones.repository.DonanteRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorDonantes {
    private static final Logger log = LoggerFactory.getLogger(GestorDonantes.class);
    private final DonanteRepository donanteRepository;
    private final ContactoRepository contactoRepository;
    private final Mapper mapper;
    private final NotificacionDispatcherService notificacionDispatcherService;
    private final GestorDirecciones gestorDirecciones;
    private final IncentivosService incentivosService;

    public GestorDonantes(Mapper mapper, DonanteRepository donanteRepository, ContactoRepository contactoRepository, NotificacionDispatcherService notificacionDispatcherService, GestorDirecciones gestorDirecciones, IncentivosService incentivosService) {
        this.mapper = mapper;
        this.donanteRepository = donanteRepository;
        this.contactoRepository = contactoRepository;
        this.notificacionDispatcherService = notificacionDispatcherService;
        this.gestorDirecciones = gestorDirecciones;
        this.incentivosService = incentivosService;
    }

    //GET
    public List<DonanteResponseDTO> getDonantes() {
        return this.obtenerDonantes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public DonanteResponseDTO getDonante(UUID uuid) {
        return mapper.toDTO(this.donanteRepository.findByIdAndActivoTrue(uuid).orElseThrow(DonanteNotFoundException::new));
    }

    public List<Donante> obtenerDonantes() {
        return donanteRepository.findByActivo(true);
    }

    public Donante obtenerDonante(UUID uuid) {
        return donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new);
    }

    //DELETE
    @Transactional
    public DonanteResponseDTO eliminarDonante(UUID uuid) {
        Donante d = this.obtenerDonante(uuid);
        if (!d.getActivo()) throw new DonanteNotFoundException();
        d.setActivo(false);
        Donante eliminado = donanteRepository.save(d);
        incentivosService.eliminarDonante(eliminado.getId());
        return mapper.toDTO(eliminado);
    }

    /** Anonimiza los datos personales del donante y elimina su cuenta de acceso (la hace el frontend). */
    @Transactional
    public void anonimizarDonante(UUID uuid) {
        Donante d = this.obtenerDonante(uuid);
        List<String> direcciones = new ArrayList<>();
        d.getMediosDeContacto().stream()
                .map(Contacto::getDireccion)
                .filter(direccion -> direccion != null && !direccion.isBlank())
                .forEach(direcciones::add);
        if (d instanceof PersonaJuridica juridica) {
            juridica.getRepresentantes().stream()
                    .map(Representante::getContacto)
                    .filter(contacto -> contacto != null && contacto.getDireccion() != null && !contacto.getDireccion().isBlank())
                    .map(Contacto::getDireccion)
                    .forEach(direcciones::add);
        }

        String mailAnonimo = "anon-" + uuid + "@anonimo.local";
        String documentoAnonimo = "ANON" + uuid.toString().replace("-", "").substring(0, 16);

        if (d instanceof PersonaHumana humana) {
            humana.setNombreYApellido("Donante anónimo");
            humana.setEdad(null);
            humana.setGenero(null);
            humana.setDireccion(null);
        } else if (d instanceof PersonaJuridica juridica) {
            juridica.setRazonSocial("Donante anónimo");
            juridica.setTipo(null);
            juridica.setRubro(null);
            juridica.getRepresentantes().clear();
        }

        d.setMail(mailAnonimo);
        d.getDocumento().setTipoDocumento(TipoDocumento.OTRO);
        d.getDocumento().setNumeroDocumento(documentoAnonimo);
        d.getMediosDeContacto().forEach(contacto ->
                contacto.setDireccion("anon-" + contacto.getId() + "@anonimo.local"));
        d.setActivo(false);
        donanteRepository.save(d);

        try {
            incentivosService.eliminarDonante(uuid);
        } catch (RuntimeException e) {
            log.warn("No se pudieron anonimizar los datos del donante {} en incentivos: {}", uuid, e.getMessage());
        }
        try {
            notificacionDispatcherService.eliminarDatosContactos(direcciones);
        } catch (RuntimeException e) {
            log.warn("No se pudieron eliminar las notificaciones del donante {}: {}", uuid, e.getMessage());
        }
    }

    //POST
    public void registrarDonante(DonanteRequestDTO dto) {
        DonanteResponseDTO donante = this.registrarDonanteSinNotificar(dto);
        ArrayList<Contacto> contactosDonante = new ArrayList<>();
        contactosDonante.add(new Contacto(donante.getMail(), TipoContacto.MAIL));
        notificacionDispatcherService.notificar(contactosDonante, "Bienvenido/a: Gracias por unirte a la iniciativa", donante.getUuid());
    }

    private DonanteResponseDTO reactivarDonante(Donante d, DonanteRequestDTO dto) {
        if (d instanceof PersonaHumana h && dto instanceof PersonaHumanaRequestPostDTO p) {
            h.setMail(p.getMail());
            h.getDocumento().setTipoDocumento(p.getDocumento().getTipoDocumento());
            h.getDocumento().setNumeroDocumento(p.getDocumento().getNumeroDocumento());
            h.setNombreYApellido(p.getNombreYApellido());
            h.setEdad(p.getEdad());
            h.setGenero(p.getGenero());
            h.setDireccion(gestorDirecciones.registrarDireccion(p.getDireccion()));
        } else if (d instanceof PersonaJuridica j && dto instanceof PersonaJuridicaRequestDTO p) {
            j.setMail(p.getMail());
            j.setRazonSocial(p.getRazonSocial());
            j.setTipo(p.getTipoPersonaJuridica());
            j.setRubro(p.getRubro());
            // representantes: reusar la lógica de actualizarPersonaJuridica
        } else {
            // el tipo no coincide (p. ej. era Humana y ahora se quiere Juridica con el mismo documento)
            throw new DonanteYaExistenteException();
        }
        d.setActivo(true);
        d.setFechaAlta(LocalDate.now());
        Donante guardado = donanteRepository.save(d);

        incentivosService.enviarDonante(new DonanteIncentivosDTO(guardado.getId(), obtenerNombreParaIncentivos(guardado)));
        guardado.getMediosDeContacto().forEach(c -> incentivosService.enviarContacto(
            guardado.getId(),
            new ContactoIncentivosDTO(c.getId(), c.getDireccion(), c.getTipoContacto().toString()))
        );

        return mapper.toDTO(guardado);
    }

    @Transactional
    public DonanteResponseDTO registrarDonanteSinNotificar(DonanteRequestDTO dto) {
        if (donanteRepository.existsByMailAndActivoTrue(dto.getMail()))
            throw new DonanteYaExistenteException();

        if (dto.getDocumento() == null)
            throw new UnprocessableEntityException("El documento es obligatorio");

        // Mismo documento ya registrado
        var porDoc = donanteRepository
            .findByDocumento_TipoDocumentoAndDocumento_NumeroDocumento(
                dto.getDocumento().getTipoDocumento(),
                dto.getDocumento().getNumeroDocumento());

        if (porDoc.isPresent()) {
            Donante existente = porDoc.get();
            if (existente.getActivo()) throw new DonanteYaExistenteException();
            return reactivarDonante(existente, dto);   // ver abajo
        }

        // Mismo mail en un donante inactivo
        var porMail = donanteRepository.findByMail(dto.getMail());
        if (porMail.isPresent() && !porMail.get().getActivo()) {
            return reactivarDonante(porMail.get(), dto);
        }

        if (donanteRepository.existsByMailAndActivoTrue(dto.getMail())) throw new  DonanteYaExistenteException();

        final Donante donante;
        if ("Humana".equals(dto.getTipo())) {
            donante = donanteRepository.save(this.toPersonaHumana((PersonaHumanaRequestPostDTO) dto));
        } else if("Juridica".equals(dto.getTipo())) {
            donante = donanteRepository.save(this.toPersonaJuridica((PersonaJuridicaRequestDTO) dto));
        } else {
            throw new UnprocessableEntityException();
        }

        incentivosService.enviarDonante(new DonanteIncentivosDTO(
            donante.getId(),
            this.obtenerNombreParaIncentivos(donante)
        ));

        donante.getMediosDeContacto().forEach(c ->
            incentivosService.enviarContacto(donante.getId(), new ContactoIncentivosDTO(
                c.getId(),
                c.getDireccion(),
                c.getTipoContacto().toString()
            ))
        );

        return mapper.toDTO(donante);
    }

    public PersonaHumana toPersonaHumana(PersonaHumanaRequestPostDTO dto) {
        ArrayList<Contacto> contactosHumana = new ArrayList<>();
        contactosHumana.add(new Contacto(dto.getMail(), TipoContacto.MAIL));
        Contacto contactoPredeterminado = contactosHumana.getFirst();

        return new PersonaHumana(
            dto.getMail(),
            dto.getDocumento(),
            dto.getNombreYApellido(),
            dto.getEdad(),
            dto.getGenero(),
            gestorDirecciones.registrarDireccion(dto.getDireccion()),
            contactoPredeterminado,
            contactosHumana
        );
    }

    public PersonaJuridica toPersonaJuridica(PersonaJuridicaRequestDTO dto) {
        ArrayList<Contacto> contactosJuridica = new ArrayList<>();
        contactosJuridica.add(new Contacto(dto.getMail(), TipoContacto.MAIL));

        return new PersonaJuridica(
            dto.getMail(),
            dto.getDocumento(),
            dto.getRazonSocial(),
            dto.getTipoPersonaJuridica(),
            dto.getRubro(),
            dto.getRepresentantes(),
            contactosJuridica
        );
    }

    private String obtenerNombreParaIncentivos(Donante donante) {
        if (donante instanceof PersonaHumana ph) {
            return ph.getNombreYApellido();
        } else if (donante instanceof PersonaJuridica pj) {
            return pj.getRazonSocial();
        } else {
            throw new UnprocessableEntityException();
        }
    }


    //PUT
    @Transactional
    public PersonaHumanaResponseDTO actualizarPersonaHumana(UUID id, PersonaHumanaRequestPutDTO dto) {
        Donante donante = this.obtenerDonante(id);
        if (!donante.getActivo()) throw new DonanteNotFoundException();
        if(!(donante instanceof PersonaHumana humana)) throw new DonanteNoEsPersonaHumanaException();

        humana.setMail(dto.getMail());
        humana.getDocumento().setNumeroDocumento(dto.getDocumento().getNumeroDocumento());
        humana.getDocumento().setTipoDocumento(dto.getDocumento().getTipoDocumento());
        humana.setNombreYApellido(dto.getNombreYApellido());
        humana.setEdad(dto.getEdad());
        humana.setGenero(dto.getGenero());
        humana.setDireccion(gestorDirecciones.registrarDireccion(dto.getDireccion()));
        humana.setMedioPredeterminado(
            humana.getMediosDeContacto()
                  .stream()
                  .filter(d -> d.getId().equals(dto.getMedioPredeterminado()))
                  .findFirst()
                  .orElseThrow(ContactoNotFoundException::new)
        );

        // TODO Siempre envía a incentivos, pero puede ser que el cambio no haya sido al nombre
        // por lo tanto es innecesario enviárselo a incentivos. No se si poner solamente un
        // if es la manera correcta o solo hard-codeo...
        incentivosService.actualizarDonante(id, new DonanteIncentivosPutDTO(
            this.obtenerNombreParaIncentivos(donante)
        ));

        return mapper.toDTO(donanteRepository.save(humana));
    }

    public PersonaJuridicaResponseDTO actualizarPersonaJuridica(UUID id, PersonaJuridicaRequestDTO dto) {
        Donante donante = this.obtenerDonante(id);
        if (!donante.getActivo()) throw new DonanteNotFoundException();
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

        // TODO Siempre envía a incentivos, pero puede ser que el cambio no haya sido al nombre
        // por lo tanto es innecesario enviárselo a incentivos. No se si poner solamente un
        // if es la manera correcta o solo hard-codeo...
        incentivosService.actualizarDonante(id, new DonanteIncentivosPutDTO(
            this.obtenerNombreParaIncentivos(juridica)
        ));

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
        if (!d.getActivo()) throw new DonanteNotFoundException();
        Contacto contacto = new Contacto(dto.getDireccion(), dto.getTipoContacto());
        Contacto guardado = contactoRepository.save(contacto);
        d.agregarContacto(guardado);
        incentivosService.enviarContacto(id, new ContactoIncentivosDTO(guardado.getId(), guardado.getDireccion(), guardado.getTipoContacto().toString()));
        return mapper.toDTO(guardado);
    }

    @Transactional
    public ContactoResponseDTO eliminarContacto(UUID uuid, Long id) {
        Contacto contacto = this.getContacto(id);
        Donante donante = donanteRepository.findById(uuid).orElseThrow(DonanteNotFoundException::new);

        if(!donante.getMediosDeContacto().contains(contacto)) throw new ContactoNotFoundException();

        contactoRepository.deleteById(id);
        donante.eliminarContacto(contacto);

        incentivosService.eliminarContacto(id);
        return mapper.toDTO(contacto);
    }


    //SCHEDULER
    @Scheduled(cron = "0 0 8 * * *")
    public void notificarDonantesInactivos() {
        donanteRepository.buscarDonantesQueNoDonanDesde(LocalDate.now().minusDays(20))
                .forEach( d ->
                    notificacionDispatcherService.notificar(d.getMediosDeContacto(), "No has donado hace tiempo! Considera realiza una donación", d.getId())
                );
    }
}
