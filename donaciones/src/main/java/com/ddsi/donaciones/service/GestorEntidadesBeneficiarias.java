package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.*;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.dto.NecesidadIndividualDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaYaExisteException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CampaniaNecesidadRecurrenteRepository;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import com.ddsi.donaciones.repository.EntidadBeneficiariaRepository;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorEntidadesBeneficiarias {
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final Mapper mapper;

    //Constructor
    @Autowired
    public GestorEntidadesBeneficiarias(Mapper mapper, EntidadBeneficiariaRepository entidadBeneficiariaRepository,  CampaniaNecesidadRepository campaniaNecesidadRepository, CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository, SubcategoriaRepository subcategoriaRepository) {
        this.mapper = mapper;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
        this.campaniaNecesidadRecurrenteRepository = campaniaNecesidadRecurrenteRepository;
        this.subcategoriaRepository = subcategoriaRepository;
    }

    public CampaniaNecesidadDTO getCampaniaNecesidad(String telefono, UUID uuid) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidad cn = eb.obtenerCampaniaNecesidad(uuid);
        return mapper.toDTO(cn);
    }

    //CRUD Entidades
    public List<EntidadBeneficiariaDTO> getEntidadesBeneficiarias() {
        return this.obtenerEntidadesBeneficiarias().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<EntidadBeneficiaria> obtenerEntidadesBeneficiarias() {
        return new ArrayList<>(entidadBeneficiariaRepository.findAll());
    }

    public EntidadBeneficiariaDTO getEntidad(String telefono) {
        return mapper.toDTO(this.obtenerEntidad(telefono));
    }

    public EntidadBeneficiaria obtenerEntidad(String telefono) {
        return entidadBeneficiariaRepository.findByTelefono(telefono).orElseThrow(EntidadBeneficiariaNotFoundException::new);
    }

    public EntidadBeneficiariaDTO eliminarEntidad(String telefono) {
        EntidadBeneficiariaDTO eb = mapper.toDTO(entidadBeneficiariaRepository.findByTelefono(telefono).orElse(null));
        entidadBeneficiariaRepository.deleteByTelefono(telefono);
        return eb;
    }

    public EntidadBeneficiariaDTO agregarEntidadBeneficiaria(EntidadBeneficiariaDTO ebDto) {
        // Verificar que no haya otra Entidad Beneficiaria con el mismo telefono
        if (entidadBeneficiariaRepository.existsByTelefono(ebDto.getTelefono())) {
            throw new EntidadBeneficiariaYaExisteException();
        }
        EntidadBeneficiaria eb = new EntidadBeneficiaria(ebDto.getRazonSocial(), ebDto.getTipo(), ebDto.getTelefono(), mapper.toEntity(ebDto.getDireccion()), ebDto.getRepresentantes());
        return mapper.toDTO(entidadBeneficiariaRepository.save(eb));
    }

    public EntidadBeneficiariaDTO actualizarEntidadBeneficiaria(String telefono, EntidadBeneficiariaDTO ebDto) {
        EntidadBeneficiaria entidadRegistrada = this.obtenerEntidad(telefono);

        //Elimino los representantes que no estan en el DTO
        entidadRegistrada.getRepresentantes().removeIf(r -> !ebDto.getRepresentantes().contains(r));

        //Agrego los representantes nuevos del DTO
        for(Representante representante : ebDto.getRepresentantes()) {
            if(!entidadRegistrada.getRepresentantes().contains(representante)) {
                entidadRegistrada.agregarRepresentante(representante);
            }
        }

        entidadRegistrada.setRazonSocial(ebDto.getRazonSocial());
        entidadRegistrada.setTipo(ebDto.getTipo());
        if(ebDto.getTelefono() != null) entidadRegistrada.setTelefono(ebDto.getTelefono());
        entidadRegistrada.setDireccion(mapper.toEntity(ebDto.getDireccion()));
        return mapper.toDTO(entidadBeneficiariaRepository.save(entidadRegistrada));
    }

    //CRUD Campañas Extraordinarias y de Periodo
    public CampaniaNecesidadDTO obtenerCampaniaDeNecesidad(UUID id) {
        return mapper.toDTO(campaniaNecesidadRepository.findById(id).orElseThrow(NecesidadNotFoundException::new));
    }

    public List<CampaniaNecesidadDTO> getNecesidadesEntidad(String telefono) {
        return this.obtenerEntidad(telefono).getNecesidades().stream().map(mapper::toDTO).toList();
    }

    @Transactional
    public CampaniaNecesidadDTO crearCampaniaNecesidadExtraordinaria(String telefono, CampaniaNecesidadDTO cndto) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidadExtraordinaria cn = new CampaniaNecesidadExtraordinaria(eb, cndto.getDescripcion(), null ,
                cndto.getSituacionExcepcional(), cndto.getFechaInicio(), true);
        cn.setNecesidades(cndto.getNecesidades().stream().map(n -> new NecesidadIndividual(subcategoriaRepository.
                findByNombre(n.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new), n.getCantidadNecesaria(), cn)).
                collect(Collectors.toCollection(ArrayList::new)));
        eb.crearCampaniaNecesidad(cn);
        return mapper.toDTO(campaniaNecesidadRepository.save(cn));
    }

    @Transactional
    public CampaniaNecesidadDTO eliminarCampania(String telefono, UUID uuid) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidad cn = eb.eliminarCampaniaNecesidad(uuid);
        return mapper.toDTO(cn);
    }

    //CRUD Campañas Recurrentes
    public CampaniaNecesidadRecurrenteDTO obtenerCampaniaRecurrenteDTO(String telefono, UUID uuid) {
        return mapper.toDTO(this.obtenerEntidad(telefono).getCampaniaRecurrente(uuid));
    }

    public CampaniaNecesidadRecurrente obtenerCampaniaRecurrente(String telefono, UUID uuid) {
        return this.obtenerEntidad(telefono).getCampaniaRecurrente(uuid);
    }

    public List<CampaniaNecesidadRecurrenteDTO> getNecesidadesRecurrentesEntidad(String telefono) {
        return this.obtenerEntidad(telefono).getCampaniasRecurrentes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    public CampaniaNecesidadRecurrenteDTO agregarNecesidadRecurrente(String telefono, CampaniaNecesidadRecurrenteDTO cnrdto) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidadRecurrente cnr = new CampaniaNecesidadRecurrente(cnrdto.getPeriodo(), cnrdto.getDescripcion(), cnrdto.getActivo(),
                cnrdto.getNecesidadesBase().stream().map(nb -> new NecesidadBase(subcategoriaRepository.
                        findByNombre(nb.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new), nb.getCantidadNecesaria())).
                        collect(Collectors.toCollection(ArrayList::new)), eb);
        eb.agregarCampaniaRecurrente(cnr);
        return mapper.toDTO(campaniaNecesidadRecurrenteRepository.save(cnr));
    }

    public CampaniaNecesidadRecurrenteDTO actualizarNecesidadRecurrente(String telefono, UUID uuid, CampaniaNecesidadRecurrenteDTO cnrdto) {
        CampaniaNecesidadRecurrente cnr = this.obtenerCampaniaRecurrente(telefono, uuid);

        cnr.setActivo(cnrdto.getActivo());
        cnr.setPeriodo(cnrdto.getPeriodo());
        cnr.setDescripcion(cnrdto.getDescripcion());
        cnr.getNecesidadesBase().clear();
        cnr.getNecesidadesBase().addAll(cnrdto.getNecesidadesBase().stream().map(dto ->
                new NecesidadBase(subcategoriaRepository.findByNombre(dto.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new),
                        dto.getCantidadNecesaria())).collect(Collectors.toCollection(ArrayList::new)));
        return mapper.toDTO(campaniaNecesidadRecurrenteRepository.save(cnr));
    }


    public NecesidadIndividual obtenerNecesidadIndividual(UUID uuid) throws NecesidadNotFoundException {
        Optional<NecesidadIndividual> necesidad = this.obtenerEntidadesBeneficiarias()
                                                      .stream()
                                                      .flatMap(
                                                           eb -> eb.getNecesidades()
                                                                   .stream()
                                                                   .flatMap(
                                                                       n -> n.getNecesidades().stream()
                                                                   )
                                                      )
                                                      .filter( ni -> ni.getUuid().equals(uuid) )
                                                      .findFirst();

        if (necesidad.isEmpty()) {
            throw new NecesidadNotFoundException();
        }

        return necesidad.get();
    }

    public NecesidadIndividualDTO obtenerNecesidadIndividualDTO(UUID uuid) throws NecesidadNotFoundException {
        return mapper.toDTO(this.obtenerNecesidadIndividual(uuid));
    }

    @Scheduled(cron = "0 0 0 1 1,5,9 *")
    public void reiniciarContadoresDeDonaciones(){
        ArrayList<EntidadBeneficiaria> entidadesBeneficiarias = new ArrayList<>(entidadBeneficiariaRepository.findAll());
        entidadesBeneficiarias.forEach(e-> e.setCantidadDeDonacionesDelCuatrimestre(0));
    }

    private void crearCampaniasDelPeriodoDeEntidadBeneficiaria(EntidadBeneficiaria entidad) {
        entidad.getCampaniasRecurrentes().forEach(CampaniaNecesidadRecurrente::crearSiguientePeriodoSiEsNecesario);
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void crearTodasLasCampaniasDelPeriodo(){
        this.obtenerEntidadesBeneficiarias()
                .forEach(this::crearCampaniasDelPeriodoDeEntidadBeneficiaria);
    }

    public void dropEntidadesBeneficiarias() {
        entidadBeneficiariaRepository.deleteAll();
    }
}
