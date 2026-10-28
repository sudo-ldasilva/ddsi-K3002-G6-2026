package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadRecurrente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadBase;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteRequestDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteResponseDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CampaniaNecesidadRecurrenteRepository;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GestorCampaniasNecesidadRecurrente {
    private final Mapper mapper;
    private final CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository;
    private final SubcategoriaRepository subcategoriaRepository;

    @Autowired
    public GestorCampaniasNecesidadRecurrente(Mapper mapper, CampaniaNecesidadRecurrenteRepository campaniaNecesidadRecurrenteRepository, SubcategoriaRepository subcategoriaRepository) {
        this.mapper = mapper;
        this.campaniaNecesidadRecurrenteRepository = campaniaNecesidadRecurrenteRepository;
        this.subcategoriaRepository = subcategoriaRepository;
    }

    public CampaniaNecesidadRecurrenteResponseDTO getCampaniaRecurrenteDTO(UUID uuid) {
        return mapper.toDTO(this.getCampaniaRecurrente(uuid));
    }

    public CampaniaNecesidadRecurrente getCampaniaRecurrente(UUID uuid) {
        return campaniaNecesidadRecurrenteRepository.findById(uuid).orElseThrow(NecesidadNotFoundException::new);
    }

    public CampaniaNecesidadRecurrenteResponseDTO actualizarNecesidadRecurrente(UUID uuid, CampaniaNecesidadRecurrenteRequestDTO cnrdto) {
        CampaniaNecesidadRecurrente cnr = this.getCampaniaRecurrente(uuid);

        cnr.setActivo(cnrdto.getActivo());
        cnr.setPeriodo(cnrdto.getPeriodo());
        cnr.setDescripcion(cnrdto.getDescripcion());
        cnr.getNecesidadesBase().clear();
        cnr.getNecesidadesBase().addAll(cnrdto.getNecesidadesBase().stream().map(dto ->
                new NecesidadBase(subcategoriaRepository.findById(dto.getSubcategoria()).orElseThrow(CategoriaNotFoundException::new),
                        dto.getCantidadNecesaria())).collect(Collectors.toCollection(ArrayList::new)));
        return mapper.toDTO(campaniaNecesidadRecurrenteRepository.save(cnr));
    }
}
