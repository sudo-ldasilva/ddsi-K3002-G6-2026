package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaYaExisteException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import com.ddsi.donaciones.repository.EntidadBeneficiariaRepository;
import org.springframework.beans.factory.annotation.Autowired;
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

    //CRUD
    public ArrayList<EntidadBeneficiariaDTO> getEntidadesBeneficiarias() {
        return entidadBeneficiariaRepository.getEntidadesBeneficiarias().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public EntidadBeneficiariaDTO getEntidad(String telefono) {
        EntidadBeneficiaria eb = entidadBeneficiariaRepository.getEntidadBeneficiariaByTelefono(telefono);
        if(eb == null) throw new EntidadBeneficiariaNotFoundException();
        return mapper.toDTO(eb);
    }

    public EntidadBeneficiariaDTO eliminarEntidad(String telefono) {
        return mapper.toDTO(entidadBeneficiariaRepository.eliminarEntidadBeneficiaria(telefono));
    }

    public void agregarEntidadBeneficiaria(EntidadBeneficiariaDTO ebDto) {
        // Verificar que no haya otra Entidad Beneficiaria con el mismo telefono
        if (entidadBeneficiariaRepository.getEntidadBeneficiariaByTelefono(ebDto.getTelefono()) != null) {
            throw new EntidadBeneficiariaYaExisteException();
        }
        EntidadBeneficiaria eb = mapper.toEntity(ebDto);
        eb.getNecesidades().forEach(campaniaNecesidadRepository::guardarCampaniaNecesidad);
        entidadBeneficiariaRepository.guardarEntidadBeneficiaria(eb);
    }

    public void reemplazarEntidadBeneficiaria(EntidadBeneficiariaDTO ebDto) {
        EntidadBeneficiaria eb = mapper.toEntity(ebDto);
        eb.getNecesidades().forEach(campaniaNecesidadRepository::guardarCampaniaNecesidad);
        entidadBeneficiariaRepository.guardarEntidadBeneficiaria(eb);
    }

    public CampaniaNecesidadDTO obtenerCampaniaDeNecesidad(UUID id) {
        ArrayList<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.getEntidadesBeneficiarias();
        for (int i = 0; i < entidadesBeneficiarias.size(); i++) {
            for (int j = 0; j < entidadesBeneficiarias.get(i).getNecesidades().size(); j++) {
                if(entidadesBeneficiarias.get(i).getNecesidades().get(j).getUuid().equals(id)){
                    return mapper.toDTO(entidadesBeneficiarias.get(i).getNecesidades().get(j));
                }
            }
        }
        throw new NecesidadNotFoundException();
    }

    public void reiniciarContadoresDeDonaciones(){
        ArrayList<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaRepository.getEntidadesBeneficiarias();
        entidadesBeneficiarias.forEach(e->{
            e.setCantidadDeDonacionesDelCuatrimestre(0);
            entidadBeneficiariaRepository.guardarEntidadBeneficiaria(e);
        });
    }

    public void dropEntidadesBeneficiarias() {
        entidadBeneficiariaRepository.drop();
    }
}
