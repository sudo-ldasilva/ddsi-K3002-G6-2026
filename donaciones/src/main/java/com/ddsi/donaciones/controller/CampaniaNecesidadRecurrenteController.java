package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.service.GestorCampaniasNecesidadRecurrente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/campaniasNecesidadRecurrente")
public class CampaniaNecesidadRecurrenteController {

    private final GestorCampaniasNecesidadRecurrente  gestorCampaniasNecesidadRecurrente;

    @Autowired
    public CampaniaNecesidadRecurrenteController(GestorCampaniasNecesidadRecurrente gestorCampaniasNecesidadRecurrente) {
        this.gestorCampaniasNecesidadRecurrente = gestorCampaniasNecesidadRecurrente;
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> getCampaniaNecesidadRecurrente(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorCampaniasNecesidadRecurrente.getCampaniaRecurrenteDTO(uuid));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> actualizarCampaniaNecesidadRecurrente(@PathVariable UUID uuid, @RequestBody CampaniaNecesidadRecurrenteDTO campania) {
        return ResponseEntity.status(200).body(gestorCampaniasNecesidadRecurrente.actualizarNecesidadRecurrente(uuid, campania));
    }
}
