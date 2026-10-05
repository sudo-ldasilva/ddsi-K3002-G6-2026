package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.*;
import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.dto.NecesidadIndividualDTO;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaYaExisteException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import com.ddsi.donaciones.repository.EntidadBeneficiariaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorEntidadesBeneficiarias {
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final Mapper mapper;

    //Constructor
    @Autowired
    private GestorEntidadesBeneficiarias(Mapper mapper, EntidadBeneficiariaRepository entidadBeneficiariaRepository,  CampaniaNecesidadRepository campaniaNecesidadRepository) {
        this.mapper = mapper;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
    }

    public CampaniaNecesidadDTO getCampaniaNecesidad(String telefono, UUID uuid) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidad cn = eb.obtenerCampaniaNecesidad(uuid);
        return mapper.toDTO(cn);
    }

    //CRUD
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

    public EntidadBeneficiariaDTO eliminarEntidad(String telefono) {
        EntidadBeneficiariaDTO eb = mapper.toDTO(entidadBeneficiariaRepository.findByTelefono(telefono).orElse(null));
        entidadBeneficiariaRepository.deleteByTelefono(telefono);
        return eb;
    }

    public void agregarEntidadBeneficiaria(EntidadBeneficiariaDTO ebDto) {
        // Verificar que no haya otra Entidad Beneficiaria con el mismo telefono
        if (entidadBeneficiariaRepository.findByTelefono(ebDto.getTelefono()).isEmpty()) {
            throw new EntidadBeneficiariaYaExisteException();
        }
        EntidadBeneficiaria eb = mapper.toEntity(ebDto);
        eb.getNecesidades().forEach(campaniaNecesidadRepository::save);
        entidadBeneficiariaRepository.save(eb);
    }

    public EntidadBeneficiariaDTO actualizarEntidadBeneficiaria(String telefono, EntidadBeneficiariaDTO ebDto) {
        EntidadBeneficiaria entidadRegistrada = this.obtenerEntidad(telefono);
        entidadRegistrada.setRazonSocial(ebDto.getRazonSocial());
        entidadRegistrada.setTipo(ebDto.getTipo());
        entidadRegistrada.setDireccion(mapper.toEntity(ebDto.getDireccion()));
        entidadRegistrada.setRepresentantes(ebDto.getRepresentantes());
        entidadRegistrada.getNecesidades().forEach(campaniaNecesidadRepository::save);
        return mapper.toDTO(entidadRegistrada);
    }

    public CampaniaNecesidadDTO obtenerCampaniaDeNecesidad(UUID id) {
        // TODO SQL Needed here
        ArrayList<EntidadBeneficiaria> entidadesBeneficiarias = new ArrayList<>(entidadBeneficiariaRepository.findAll());
        for (EntidadBeneficiaria entidadBeneficiaria : entidadesBeneficiarias) {
            for (int j = 0; j < entidadBeneficiaria.getNecesidades().size(); j++) {
                if (entidadBeneficiaria.getNecesidades().get(j).getUuid().equals(id)) {
                    return mapper.toDTO(entidadBeneficiaria.getNecesidades().get(j));
                }
            }
        }
        throw new NecesidadNotFoundException();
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

    public List<CampaniaNecesidadDTO> getNecesidadesEntidad(String telefono) {
        return this.obtenerEntidad(telefono).getNecesidades().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public void agregarNecesidadRecurrente(String telefono, CampaniaNecesidadRecurrenteDTO cnrdto) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidadRecurrente cnr = new CampaniaNecesidadRecurrente(cnrdto.getPeriodo(), cnrdto.getDescripcion(), cnrdto.getActivo(),
                cnrdto.getNecesidadesBase().stream().map(mapper::toEntity).collect(Collectors.toCollection(ArrayList::new)), eb);
        eb.agregarCampaniaRecurrente(cnr);
    }

    public List<CampaniaNecesidadRecurrenteDTO>  getNecesidadesRecurrentesEntidad(String telefono) {
        return this.obtenerEntidad(telefono).getCampaniasRecurrentes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public CampaniaNecesidadRecurrenteDTO obtenerCampaniaRecurrente(String telefono, UUID uuid) {
        return mapper.toDTO(this.obtenerEntidad(telefono).getCampaniaRecurrente(uuid));
    }

    public CampaniaNecesidadDTO crearCampaniaNecesidadExtraordinaria(String telefono, CampaniaNecesidadDTO cndto) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidadExtraordinaria cn = new CampaniaNecesidadExtraordinaria(eb, cndto.getDescripcion(), null ,
                cndto.getSituacionExcepcional(), cndto.getFechaInicio());
        cn.setNecesidades(cndto.getNecesidades().stream().map(n -> new NecesidadIndividual(mapper.toEntity(n.getSubcategoria()),
                n.getCantidadNecesaria(), cn)).collect(Collectors.toCollection(ArrayList::new)));
        campaniaNecesidadRepository.save(cn);
        eb.crearCampaniaNecesidad(cn);
        return mapper.toDTO(cn);
    }

    public CampaniaNecesidadDTO eliminarCampania(String telefono, UUID uuid) {
        EntidadBeneficiaria eb = this.obtenerEntidad(telefono);
        CampaniaNecesidad cn = eb.eliminarCampaniaNecesidad(uuid);
        campaniaNecesidadRepository.deleteById(uuid);
        return mapper.toDTO(cn);
    }

    public void dropEntidadesBeneficiarias() {
        entidadBeneficiariaRepository.deleteAll();
    }
}
