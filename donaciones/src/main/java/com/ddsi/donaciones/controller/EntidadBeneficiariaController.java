package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadExtraordinaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadRecurrente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/entidadesBeneficiarias")
public class EntidadBeneficiariaController{

    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;
    private final Mapper mapper;

    public EntidadBeneficiariaController(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias, Mapper mapper) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ArrayList<EntidadBeneficiariaDTO>> getEntidades(){
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getEntidadesBeneficiarias());
    }

    @PostMapping
    public ResponseEntity<EntidadBeneficiariaDTO> agregarEntidadBeneficiaria(@RequestBody EntidadBeneficiariaDTO entidad) {
        gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(entidad);
        return ResponseEntity.status(201).body(entidad);
    }

    @GetMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> getEntidadBeneficiaria(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getEntidad(telefono));
    }

    @PutMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> actualizarEntidadBeneficiaria(@PathVariable String telefono, @RequestBody EntidadBeneficiariaDTO entidadCambiada) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.actualizarEntidadBeneficiaria(telefono, entidadCambiada));
    }

    @DeleteMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> eliminarEntidadBeneficiaria(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.eliminarEntidad(telefono));
    }

    @GetMapping("/{telefono}/necesidades")
    public ResponseEntity<ArrayList<CampaniaNecesidadDTO>> getNecesidades(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getNecesidadesEntidad(telefono));
    }

    @PostMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> subirCampaniaNecesidad(@PathVariable String telefono, @RequestBody CampaniaNecesidadRecurrenteDTO cnr) {
        gestorEntidadesBeneficiarias.agregarNecesidadRecurrente(telefono, cnr);
        return ResponseEntity.status(201).body(cnr);
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<ArrayList<CampaniaNecesidadRecurrenteDTO>> getCampaniaNecesidad(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getNecesidadesRecurrentesEntidad(telefono));
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes/{uuid}")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> getCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.obtenerCampaniaRecurrente(telefono, uuid));
    }

    @PostMapping("/{telefono}/necesidadesExtraordinarias")
    public ResponseEntity<CampaniaNecesidadDTO> crearCampaniaNecesidadExtraordinaria(@PathVariable String telefono, @RequestBody CampaniaNecesidadDTO campania) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.crearCampaniaNecesidadExtraordinaria(telefono, campania));
    }

/* TODO Revisar

    @GetMapping("/{telefono}/necesidades/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> modificarCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid) {
        EntidadBeneficiaria eb = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono));
        CampaniaNecesidad cn = eb.obtenerCampaniaNecesidad(uuid);
        return ResponseEntity.status(200).body(mapper.toDTO(cn));
    }

 */

    @DeleteMapping("/{telefono}/necesidades/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> eliminarCampania(@PathVariable String telefono, @PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.eliminarCampania(telefono, uuid));
    }
}
