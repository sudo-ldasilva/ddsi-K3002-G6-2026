package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.service.GestorCampaniasNecesidad;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/campaniasNecesidad")
public class CampaniaNecesidadController {

    private final GestorCampaniasNecesidad gestorCampaniasNecesidad;

    @Autowired
    public CampaniaNecesidadController(GestorCampaniasNecesidad gestorCampaniasNecesidad) {
        this.gestorCampaniasNecesidad = gestorCampaniasNecesidad;
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> getCampaniaNecesidadEnParticular(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorCampaniasNecesidad.getCampaniaNecesidadDTO(uuid));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> eliminarCampania(@PathVariable String telefono, @PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorCampaniasNecesidad.eliminarCampania(uuid));
    }

    @PostMapping("/{uuidCampania}/asignaciones/{uuidDonacion}")
    public ResponseEntity<Void> asignarDonacion(@PathVariable UUID uuidCampania, @PathVariable UUID uuidDonacion) {
        gestorCampaniasNecesidad.asignarDonacionIndependiente(uuidCampania, uuidDonacion);
        return ResponseEntity.noContent().build();
    }
}
