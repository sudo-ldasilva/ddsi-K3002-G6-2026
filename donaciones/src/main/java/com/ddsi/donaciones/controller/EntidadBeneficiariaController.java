package com.ddsi.donaciones.controller;

import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/entidadesBeneficiarias")
public class EntidadBeneficiariaController {

    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;

    public EntidadBeneficiariaController(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
    }

    @GetMapping
    public ResponseEntity<List<EntidadBeneficiariaDTO>> getEntidades(){
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getEntidadesBeneficiariasDTO());
    }

    @GetMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> getEntidadBeneficiaria(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getEntidadDTO(telefono));
    }

    @PostMapping
    public ResponseEntity<EntidadBeneficiariaDTO> agregarEntidadBeneficiaria(@RequestBody EntidadBeneficiariaDTO entidad) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(entidad));
    }

    @PutMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> actualizarEntidadBeneficiaria(@PathVariable String telefono, @RequestBody EntidadBeneficiariaDTO entidadCambiada) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.actualizarEntidadBeneficiaria(telefono, entidadCambiada));
    }

    @DeleteMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> eliminarEntidadBeneficiaria(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.eliminarEntidad(telefono));
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<List<CampaniaNecesidadRecurrenteDTO>> getCampaniasNecesidadRecurrente(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getNecesidadesRecurrentesEntidad(telefono));
    }

    @PostMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> agregarCampaniaNecesidadRecurrente(@PathVariable String telefono, @RequestBody CampaniaNecesidadRecurrenteDTO cnr) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.agregarNecesidadRecurrente(telefono, cnr));
    }

    @GetMapping("/{telefono}/necesidades")
    public ResponseEntity<List<CampaniaNecesidadDTO>> getNecesidades(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getNecesidadesEntidadDTO(telefono));
    }

    @PostMapping("/{telefono}/necesidadesExtraordinarias")
    public ResponseEntity<CampaniaNecesidadDTO> crearCampaniaNecesidadExtraordinaria(@PathVariable String telefono, @RequestBody CampaniaNecesidadDTO campania) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.crearCampaniaNecesidadExtraordinaria(telefono, campania));
    }

}
