package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.*;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaYaExisteException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorEntidadesBeneficiarias {
    private static final Logger log = LoggerFactory.getLogger(GestorEntidadesBeneficiarias.class);
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository;
    private final NecesidadIndividualRepository necesidadIndividualRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final Mapper mapper;
    private final GestorDirecciones gestorDirecciones;
    private final NotificacionDispatcherService notificacionDispatcherService;

    //Constructor
    @Autowired
    public GestorEntidadesBeneficiarias(Mapper mapper, EntidadBeneficiariaRepository entidadBeneficiariaRepository,  CampaniaNecesidadRepository campaniaNecesidadRepository, CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository, NecesidadIndividualRepository necesidadIndividualRepository, SubcategoriaRepository subcategoriaRepository, GestorDirecciones gestorDirecciones, NotificacionDispatcherService notificacionDispatcherService) {
        this.mapper = mapper;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
        this.campaniaNecesidadRecurrenteRepository = campaniaNecesidadRecurrenteRepository;
        this.necesidadIndividualRepository = necesidadIndividualRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.gestorDirecciones = gestorDirecciones;
        this.notificacionDispatcherService = notificacionDispatcherService;
    }


    //CRUD Entidades
    public List<EntidadBeneficiariaResponseDTO> getEntidadesBeneficiariasDTO() {
        return this.getEntidadesBeneficiarias().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<EntidadBeneficiaria> getEntidadesBeneficiarias() {
        return entidadBeneficiariaRepository.findByActivo(true);
    }

    public EntidadBeneficiariaResponseDTO getEntidadDTO(UUID uuid) {
        return mapper.toDTO(this.getEntidad(uuid));
    }

    public EntidadBeneficiaria getEntidad(UUID uuid) {
        return entidadBeneficiariaRepository.findById(uuid).orElseThrow(EntidadBeneficiariaNotFoundException::new);
    }

    public EntidadBeneficiariaResponseDTO eliminarEntidad(UUID uuid) {
        EntidadBeneficiaria eb = this.getEntidad(uuid);
        if (!eb.getActivo()) throw new EntidadBeneficiariaNotFoundException();
        eb.setActivo(false);
        entidadBeneficiariaRepository.save(eb);
        return mapper.toDTO(eb);
    }

    /** Anonimiza los datos personales de la entidad beneficiaria y de sus representantes. */
    @Transactional
    public void anonimizarEntidad(UUID uuid) {
        EntidadBeneficiaria eb = this.getEntidad(uuid);
        List<String> direcciones = eb.getRepresentantes().stream()
                .map(Representante::getContacto)
                .filter(contacto -> contacto != null && contacto.getDireccion() != null && !contacto.getDireccion().isBlank())
                .map(Contacto::getDireccion)
                .toList();

        String telefonoAnonimo = "ANON" + uuid.toString().replace("-", "").substring(0, 10);
        eb.setRazonSocial("Entidad anónima");
        eb.setTipo("Anónima");
        eb.setTelefono(telefonoAnonimo);
        eb.setDireccion(null);
        eb.getRepresentantes().clear();
        eb.setActivo(false);
        entidadBeneficiariaRepository.save(eb);

        try {
            notificacionDispatcherService.eliminarDatosContactos(direcciones);
        } catch (RuntimeException e) {
            log.warn("No se pudieron eliminar las notificaciones de la entidad {}: {}", uuid, e.getMessage());
        }
    }

    @Transactional
    public EntidadBeneficiariaResponseDTO agregarEntidadBeneficiaria(EntidadBeneficiariaRequestDTO ebDto) {
        // Buscar una entidad previamente eliminada.
        var existente = entidadBeneficiariaRepository.findByTelefonoAndActivoFalse(ebDto.getTelefono());

        if (existente.isPresent()) {
            EntidadBeneficiaria eb = existente.get();

            eb.setRazonSocial(ebDto.getRazonSocial());
            eb.setTipo(ebDto.getTipo());
            eb.setDireccion(
                gestorDirecciones.registrarDireccion(ebDto.getDireccion())
            );

            eb.getRepresentantes().clear();
            eb.getRepresentantes().addAll(ebDto.getRepresentantes());

            eb.setActivo(true);

            return mapper.toDTO(entidadBeneficiariaRepository.save(eb));
        }

        if (entidadBeneficiariaRepository.existsByTelefonoAndActivoTrue(ebDto.getTelefono())) {
            throw new EntidadBeneficiariaYaExisteException();
        }

        EntidadBeneficiaria eb = new EntidadBeneficiaria(
            ebDto.getRazonSocial(),
            ebDto.getTipo(),
            ebDto.getTelefono(),
            gestorDirecciones.registrarDireccion(ebDto.getDireccion()),
            ebDto.getRepresentantes()
        );

        return mapper.toDTO(entidadBeneficiariaRepository.save(eb));
    }

    @Transactional
    public EntidadBeneficiariaResponseDTO actualizarEntidadBeneficiaria(UUID uuid, EntidadBeneficiariaRequestDTO ebDto) {
        EntidadBeneficiaria entidadRegistrada = this.getEntidad(uuid);
        if (!entidadRegistrada.getActivo()) throw new EntidadBeneficiariaNotFoundException();

        //Elimino los representantes que no estan en el DTO
        entidadRegistrada.getRepresentantes().removeIf(r -> !ebDto.getRepresentantes().contains(r));

        //Agrego los representantes nuevos del DTO
        for (Representante representante : ebDto.getRepresentantes()) {
            if (!entidadRegistrada.getRepresentantes().contains(representante)) {
                entidadRegistrada.agregarRepresentante(representante);
            }
        }

        entidadRegistrada.setTelefono(ebDto.getTelefono());
        entidadRegistrada.setRazonSocial(ebDto.getRazonSocial());
        entidadRegistrada.setTipo(ebDto.getTipo());
        entidadRegistrada.setDireccion(gestorDirecciones.registrarDireccion(ebDto.getDireccion()));
        return mapper.toDTO(entidadBeneficiariaRepository.save(entidadRegistrada));
    }

    //CRUD Campañas Extraordinarias y de Periodo
    public List<CampaniaNecesidadResponseDTO> getNecesidadesEntidadDTO(UUID uuid) {
        return this.getEntidad(uuid).getNecesidades().stream().map(mapper::toDTO).toList();
    }

    @Transactional
    public CampaniaNecesidadResponseDTO crearCampaniaNecesidadExtraordinaria(UUID uuid, CampaniaNecesidadRequestDTO cndto) {
        EntidadBeneficiaria eb = this.getEntidad(uuid);
        if (!eb.getActivo()) throw new EntidadBeneficiariaNotFoundException();
        CampaniaNecesidadExtraordinaria cn = new CampaniaNecesidadExtraordinaria(
            eb,
            cndto.getDescripcion(),
            null,
            cndto.getSituacionExcepcional(),
            LocalDate.now(),
            true
        );
        cn.setNecesidades(
                cndto.getNecesidades()
                     .stream()
                     .map(n ->
                         new NecesidadIndividual(
                             subcategoriaRepository.findById(n.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new),
                             n.getCantidadNecesaria(),
                             cn
                         )
                     ).collect(Collectors.toCollection(ArrayList::new))
        );
        eb.crearCampaniaNecesidad(cn);
        return mapper.toDTO(campaniaNecesidadRepository.save(cn));
    }

    //CRUD Campañas Recurrentes
    public List<CampaniaNecesidadRecurrenteResponseDTO> getNecesidadesRecurrentesEntidad(UUID uuid) {
        return this.getEntidad(uuid).getCampaniasRecurrentes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    public CampaniaNecesidadRecurrenteResponseDTO agregarNecesidadRecurrente(UUID uuid, CampaniaNecesidadRecurrenteRequestDTO cnrdto) {
        EntidadBeneficiaria eb = this.getEntidad(uuid);
        if (!eb.getActivo()) throw new EntidadBeneficiariaNotFoundException();
        CampaniaNecesidadRecurrente cnr = new CampaniaNecesidadRecurrente(
            cnrdto.getPeriodo(),
            cnrdto.getDescripcion(),
            true,
            cnrdto.getNecesidadesBase().stream().map(nb ->
                new NecesidadBase(
                    subcategoriaRepository.findById(nb.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new),
                    nb.getCantidadNecesaria()
                )
            ).collect(Collectors.toCollection(ArrayList::new)),
            eb
        );
        eb.agregarCampaniaRecurrente(cnr);
        return mapper.toDTO(campaniaNecesidadRecurrenteRepository.save(cnr));
    }

    public NecesidadIndividual getNecesidadIndividual(UUID uuid) {
        return necesidadIndividualRepository.findById(uuid).orElseThrow(NecesidadNotFoundException::new);
    }

    public NecesidadIndividualResponseDTO getNecesidadIndividualDTO(UUID uuid) {
        return mapper.toDTO(this.getNecesidadIndividual(uuid));
    }

    private void crearCampaniasDelPeriodoDeEntidadBeneficiaria(EntidadBeneficiaria entidad) {
        entidad.getCampaniasRecurrentes().forEach(cnr -> {
            cnr.crearSiguientePeriodoSiEsNecesario();
            campaniaNecesidadRecurrenteRepository.save(cnr);
        });
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void crearTodasLasCampaniasDelPeriodo(){
        this.getEntidadesBeneficiarias()
                .forEach(this::crearCampaniasDelPeriodoDeEntidadBeneficiaria);
    }

    @Scheduled(cron = "0 0 0 1 1,5,9 *")
    public void reiniciarContadoresDeDonaciones(){
        ArrayList<EntidadBeneficiaria> entidadesBeneficiarias = new ArrayList<>(this.getEntidadesBeneficiarias());
        entidadesBeneficiarias.forEach(e-> {
            e.setCantidadDeDonacionesDelCuatrimestre(0);
            entidadBeneficiariaRepository.save(e);
        });
    }
}
