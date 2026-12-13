package com.ddsi.donaciones.controller;

import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorDonantes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/donantes")
public class DonanteController {

    private final GestorDonantes gestorDonantes;
    private final GestorDonaciones gestorDonaciones;

    public DonanteController(GestorDonantes gestorDonantes, GestorDonaciones gestorDonaciones) {
        this.gestorDonantes = gestorDonantes;
        this.gestorDonaciones = gestorDonaciones;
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

    /** Anonimiza los datos personales del donante conservando su historial de donaciones. */
    @DeleteMapping("/{uuid}/datos")
    public ResponseEntity<Void> eliminarDatosDonante(@PathVariable UUID uuid) {
        gestorDonantes.anonimizarDonante(uuid);
        return ResponseEntity.noContent().build();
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

    @DeleteMapping("/{uuid}/contactos/{id}")
    public ResponseEntity<ContactoResponseDTO> eliminarContacto(@PathVariable UUID uuid, @PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorDonantes.eliminarContacto(uuid, id));
    }

    @GetMapping("/{uuid}/donacionesIndependientes")
    public ResponseEntity<Page<DonacionIndependienteDTO>> getDonacionesDeDonante(
            @PathVariable UUID uuid,
            @RequestParam(required = false) EstadoDeDonacion estado,
            @RequestParam(required = false) Long categoria,
            @RequestParam(required = false) Long subcategoria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("fechaCreacion").descending());
        return ResponseEntity.ok(gestorDonaciones.buscarDonacionesDeDonante(uuid, estado, categoria, subcategoria, pageable));
    }
}
