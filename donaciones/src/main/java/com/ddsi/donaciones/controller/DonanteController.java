package com.ddsi.donaciones.controller;

import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.service.GestorDonantes;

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
@RequestMapping("/donantes")
public class DonanteController {

    private final GestorDonantes gestorDonantes;

    public DonanteController(GestorDonantes gestorDonantes) {
        this.gestorDonantes = gestorDonantes;
    }

    @GetMapping
    public ResponseEntity<List<DonanteResponseDTO>> getDonantes() {
        return ResponseEntity.status(200).body(gestorDonantes.getDonantes());
    }

    @PostMapping("/humanos")
    public ResponseEntity<PersonaHumanaResponseDTO> crearHumano(@RequestBody PersonaHumanaRequestPostDTO donante) {
        // TODO gestorDonantes.registrarDonante(donante);
        return ResponseEntity.status(201).body((PersonaHumanaResponseDTO) gestorDonantes.registrarDonanteSinNotificar(donante));
    }

    @PostMapping("/juridicos")
    public ResponseEntity<PersonaJuridicaResponseDTO> crearJuridico(@RequestBody PersonaJuridicaRequestDTO donante) {
        // TODO gestorDonantes.registrarDonante(pj);
        return ResponseEntity.status(201).body((PersonaJuridicaResponseDTO) gestorDonantes.registrarDonanteSinNotificar(donante));
    }

    @PutMapping("/humanos/{uuid}")
    public ResponseEntity<PersonaHumanaResponseDTO> modificarHumano(@PathVariable UUID uuid, @RequestBody PersonaHumanaRequestPutDTO cambios) {
        return ResponseEntity.status(201).body(gestorDonantes.actualizarPersonaHumana(uuid, cambios));
    }

    @PutMapping("/juridicos/{uuid}")
    public ResponseEntity<PersonaJuridicaResponseDTO> modificarJuridico(@PathVariable UUID uuid, @RequestBody PersonaJuridicaRequestDTO cambios) {
        return ResponseEntity.status(201).body(gestorDonantes.actualizarPersonaJuridica(uuid, cambios));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<DonanteResponseDTO> deleteDonante(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorDonantes.eliminarDonante(uuid));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<DonanteResponseDTO> getDonante(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorDonantes.getDonante(uuid));
    }

    @GetMapping("/{uuid}/contactos")
    public ResponseEntity<List<ContactoResponseDTO>> getContactos(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorDonantes.getContactosDonante(uuid));
    }

    @PostMapping("/{uuid}/contactos")
    public ResponseEntity<ContactoResponseDTO> crearContacto(@PathVariable UUID uuid, @RequestBody ContactoRequestDTO contacto) {
        return ResponseEntity.status(201).body(gestorDonantes.agregarContactoADonante(uuid, contacto));
    }

    @DeleteMapping("{uuid}/contactos/{id}")
    public ResponseEntity<ContactoResponseDTO> eliminarContacto(@PathVariable UUID uuid, @PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorDonantes.eliminarContacto(uuid, id));
    }
}
