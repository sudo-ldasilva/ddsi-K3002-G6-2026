package com.ddsi.donaciones.controller;

import java.util.UUID;

import com.ddsi.donaciones.dto.NecesidadIndividualDTO;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/necesidadesIndividuales")
public class NecesidadController {

    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;
    private final Mapper mapper;

    public NecesidadController(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias, Mapper mapper) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
        this.mapper = mapper;
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<NecesidadIndividualDTO> getNecesidades(@PathVariable UUID uuid){
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.obtenerNecesidadIndividualDTO(uuid));
    }
}
