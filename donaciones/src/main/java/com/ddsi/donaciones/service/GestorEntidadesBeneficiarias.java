package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.*;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.dto.NecesidadIndividualDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.DireccionNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaYaExisteException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorEntidadesBeneficiarias {
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository;
    private final NecesidadIndividualRepository necesidadIndividualRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final Mapper mapper;
    private final GestorDirecciones gestorDirecciones;

    //Constructor
    @Autowired
    public GestorEntidadesBeneficiarias(Mapper mapper, EntidadBeneficiariaRepository entidadBeneficiariaRepository,  CampaniaNecesidadRepository campaniaNecesidadRepository, CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository, NecesidadIndividualRepository necesidadIndividualRepository, SubcategoriaRepository subcategoriaRepository, GestorDirecciones gestorDirecciones) {
        this.mapper = mapper;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
        this.campaniaNecesidadRecurrenteRepository = campaniaNecesidadRecurrenteRepository;
        this.necesidadIndividualRepository = necesidadIndividualRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.gestorDirecciones = gestorDirecciones;
    }


    //CRUD Entidades
    public List<EntidadBeneficiariaDTO> getEntidadesBeneficiariasDTO() {
        return this.getEntidadesBeneficiarias().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<EntidadBeneficiaria> getEntidadesBeneficiarias() {
        return new ArrayList<>(entidadBeneficiariaRepository.findAll());
    }

    public EntidadBeneficiariaDTO getEntidadDTO(String telefono) {
        return mapper.toDTO(this.getEntidad(telefono));
    }

    public EntidadBeneficiaria getEntidad(String telefono) {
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
        EntidadBeneficiaria eb = new EntidadBeneficiaria(ebDto.getRazonSocial(), ebDto.getTipo(), ebDto.getTelefono(), gestorDirecciones.registrarDireccion(ebDto.getDireccion()), ebDto.getRepresentantes());
        return mapper.toDTO(entidadBeneficiariaRepository.save(eb));
    }

    public EntidadBeneficiariaDTO actualizarEntidadBeneficiaria(String telefono, EntidadBeneficiariaDTO ebDto) {
        EntidadBeneficiaria entidadRegistrada = this.getEntidad(telefono);

        //Elimino los representantes que no estan en el DTO
        entidadRegistrada.getRepresentantes().removeIf(r -> !ebDto.getRepresentantes().contains(r));

        //Agrego los representantes nuevos del DTO
        for(Representante representante : ebDto.getRepresentantes()) {
            if(!entidadRegistrada.getRepresentantes().contains(representante)) {
                entidadRegistrada.agregarRepresentante(representante);
            }
        }

        if(ebDto.getTelefono() != null) entidadRegistrada.setTelefono(ebDto.getTelefono());
        entidadRegistrada.setRazonSocial(ebDto.getRazonSocial());
        entidadRegistrada.setTipo(ebDto.getTipo());
        entidadRegistrada.setDireccion(gestorDirecciones.registrarDireccion(ebDto.getDireccion()));
        return mapper.toDTO(entidadBeneficiariaRepository.save(entidadRegistrada));
    }

    //CRUD Campañas Extraordinarias y de Periodo
    public List<CampaniaNecesidadDTO> getNecesidadesEntidadDTO(String telefono) {
        return this.getEntidad(telefono).getNecesidades().stream().map(mapper::toDTO).toList();
    }

    @Transactional
    public CampaniaNecesidadDTO crearCampaniaNecesidadExtraordinaria(String telefono, CampaniaNecesidadDTO cndto) {
        EntidadBeneficiaria eb = this.getEntidad(telefono);
        CampaniaNecesidadExtraordinaria cn = new CampaniaNecesidadExtraordinaria(eb, cndto.getDescripcion(), null ,
                cndto.getSituacionExcepcional(), LocalDate.now(), true);
        cn.setNecesidades(cndto.getNecesidades().stream().map(n -> new NecesidadIndividual(subcategoriaRepository.
                findByNombre(n.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new), n.getCantidadNecesaria(), cn)).
                collect(Collectors.toCollection(ArrayList::new)));
        eb.crearCampaniaNecesidad(cn);
        return mapper.toDTO(campaniaNecesidadRepository.save(cn));
    }

    //CRUD Campañas Recurrentes
    public List<CampaniaNecesidadRecurrenteDTO> getNecesidadesRecurrentesEntidad(String telefono) {
        return this.getEntidad(telefono).getCampaniasRecurrentes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    public CampaniaNecesidadRecurrenteDTO agregarNecesidadRecurrente(String telefono, CampaniaNecesidadRecurrenteDTO cnrdto) {
        EntidadBeneficiaria eb = this.getEntidad(telefono);
        CampaniaNecesidadRecurrente cnr = new CampaniaNecesidadRecurrente(cnrdto.getPeriodo(), cnrdto.getDescripcion(), cnrdto.getActivo(),
                cnrdto.getNecesidadesBase().stream().map(nb -> new NecesidadBase(subcategoriaRepository.
                        findByNombre(nb.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new), nb.getCantidadNecesaria())).
                        collect(Collectors.toCollection(ArrayList::new)), eb);
        eb.agregarCampaniaRecurrente(cnr);
        return mapper.toDTO(campaniaNecesidadRecurrenteRepository.save(cnr));
    }


    public NecesidadIndividual getNecesidadIndividual(UUID uuid) throws NecesidadNotFoundException {
        return necesidadIndividualRepository.findById(uuid).orElseThrow(NecesidadNotFoundException::new);
    }

    public NecesidadIndividualDTO getNecesidadIndividualDTO(UUID uuid) throws NecesidadNotFoundException {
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
        ArrayList<EntidadBeneficiaria> entidadesBeneficiarias = new ArrayList<>(entidadBeneficiariaRepository.findAll());
        entidadesBeneficiarias.forEach(e-> {
            e.setCantidadDeDonacionesDelCuatrimestre(0);
            entidadBeneficiariaRepository.save(e);
        });
    }
}
