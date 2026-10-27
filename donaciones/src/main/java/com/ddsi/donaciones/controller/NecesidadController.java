package com.ddsi.donaciones.controller;

import java.util.UUID;

import com.ddsi.donaciones.dto.NecesidadIndividualResponseDTO;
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

    public NecesidadController(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<NecesidadIndividualResponseDTO> getNecesidades(@PathVariable UUID uuid){
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getNecesidadIndividualDTO(uuid));
    }
}
