package com.ddsi.donaciones.controller;

import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/entidadesBeneficiarias")
public class EntidadBeneficiariaController {

    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;
    private final GestorDonaciones gestorDonaciones;

    public EntidadBeneficiariaController(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias, GestorDonaciones gestorDonaciones) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
        this.gestorDonaciones = gestorDonaciones;
    }

    @GetMapping
    public ResponseEntity<List<EntidadBeneficiariaResponseDTO>> getEntidades(){
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getEntidadesBeneficiariasDTO());
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<EntidadBeneficiariaResponseDTO> getEntidadBeneficiaria(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getEntidadDTO(uuid));
    }

    @PostMapping
    public ResponseEntity<EntidadBeneficiariaResponseDTO> agregarEntidadBeneficiaria(@RequestBody EntidadBeneficiariaRequestDTO entidad) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(entidad));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<EntidadBeneficiariaResponseDTO> actualizarEntidadBeneficiaria(@PathVariable UUID uuid, @RequestBody EntidadBeneficiariaRequestDTO entidadCambiada) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.actualizarEntidadBeneficiaria(uuid, entidadCambiada));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<EntidadBeneficiariaResponseDTO> eliminarEntidadBeneficiaria(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.eliminarEntidad(uuid));
    }

    /** Anonimiza los datos personales de la entidad y de sus representantes. */
    @DeleteMapping("/{uuid}/datos")
    public ResponseEntity<Void> eliminarDatosEntidadBeneficiaria(@PathVariable UUID uuid) {
        gestorEntidadesBeneficiarias.anonimizarEntidad(uuid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{uuid}/necesidadesRecurrentes")
    public ResponseEntity<List<CampaniaNecesidadRecurrenteResponseDTO>> getCampaniasNecesidadRecurrente(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getNecesidadesRecurrentesEntidad(uuid));
    }

    @PostMapping("/{uuid}/necesidadesRecurrentes")
    public ResponseEntity<CampaniaNecesidadRecurrenteResponseDTO> agregarCampaniaNecesidadRecurrente(@PathVariable UUID uuid, @RequestBody CampaniaNecesidadRecurrenteRequestDTO cnr) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.agregarNecesidadRecurrente(uuid, cnr));
    }

    @GetMapping("/{uuid}/necesidades")
    public ResponseEntity<List<CampaniaNecesidadResponseDTO>> getNecesidades(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getNecesidadesEntidadDTO(uuid));
    }

    @PostMapping("/{uuid}/necesidadesExtraordinarias")
    public ResponseEntity<CampaniaNecesidadResponseDTO> crearCampaniaNecesidadExtraordinaria(@PathVariable UUID uuid, @RequestBody CampaniaNecesidadRequestDTO campania) {
        return ResponseEntity.status(201).body(gestorEntidadesBeneficiarias.crearCampaniaNecesidadExtraordinaria(uuid, campania));
    }

    @GetMapping("/{uuid}/donacionesAsignadas")
    public ResponseEntity<Page<DonacionIndependienteDTO>> getDonacionesDeEntidad(
            @PathVariable UUID uuid,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaCreacion").descending());
        return ResponseEntity.ok(gestorDonaciones.buscarDonacionesDeEntidad(uuid, pageable));
    }
}
