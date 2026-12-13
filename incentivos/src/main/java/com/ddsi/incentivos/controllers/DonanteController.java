package com.ddsi.incentivos.controllers;

import java.util.List;
import java.util.UUID;

import com.ddsi.incentivos.dto.ContactoRequestDTO;
import com.ddsi.incentivos.dto.DonanteRequestDTO;
import com.ddsi.incentivos.dto.DonanteRequestPutDTO;
import com.ddsi.incentivos.dto.DonanteResponseDTO;
import com.ddsi.incentivos.dto.RankingResponseDTO;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donantes")
public class DonanteController {

    private final GestorIncentivos gestorIncentivos;

    public DonanteController(GestorIncentivos gestorIncentivos) {
        this.gestorIncentivos = gestorIncentivos;
    }

    @PostMapping
    public ResponseEntity<DonanteResponseDTO> crearDonante(@RequestBody DonanteRequestDTO donante) {
        return ResponseEntity.status(201).body(gestorIncentivos.crearDonante(donante));
    }

    // TODO Testing
    @GetMapping
    public ResponseEntity<List<DonanteResponseDTO>> verDonantes() {
        return ResponseEntity.status(200).body(gestorIncentivos.getDonantes());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DonanteResponseDTO> eliminarDonante(@PathVariable UUID id) {
        return ResponseEntity.status(200).body(gestorIncentivos.eliminarDonante(id));
    }

    /*
     ranking de un mes ya cerrado, por ejemplo: ?anio=2026&mes=11
     Si no hay parámetros, devuelve el del último mes cerrado!
     Peeero si el mes es el actual o uno futuro -> 400 (MesDeRankingInvalidoException)
     */
    @GetMapping("/ranking")
    public ResponseEntity<RankingResponseDTO> getRanking(@RequestParam(required = false) Integer anio,
                                                         @RequestParam(required = false) Integer mes) {
        return ResponseEntity.status(200).body(gestorIncentivos.rankingMensual(anio, mes));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<DonanteResponseDTO> getEnEspecifico(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getDonanteDTO(uuid));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<DonanteResponseDTO> actualizaDonante(@PathVariable UUID uuid, @RequestBody DonanteRequestPutDTO donante) {
        return ResponseEntity.status(200).body(gestorIncentivos.actualizarDonante(uuid, donante));
    }

    @PutMapping("/{uuid}/mostrarInsignias")
    public ResponseEntity<DonanteResponseDTO> actualizaDonanteMostrarInsignias(@PathVariable UUID uuid, @RequestBody Boolean b) {
        return ResponseEntity.status(200).body(gestorIncentivos.actualizarDonanteMostrarInsignias(uuid, b));
    }

    @GetMapping("/{uuid}/insignias")
    public ResponseEntity<List<Insignia>> getInsignias(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getInsigniasDonante(uuid));
    }

    @GetMapping("/{uuid}/mision")
    public ResponseEntity<Mision> getMision(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getMision(uuid));
    }

    @GetMapping("/{uuid}/metricas")
    public ResponseEntity<Integer> getMetricas(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getDonante(uuid).getProgresoActual());
    }

    @PostMapping("/{uuid}/contactos")
    public ResponseEntity<Contacto> agregarContacto(@PathVariable UUID uuid, @RequestBody ContactoRequestDTO contacto) {
        return ResponseEntity.status(201).body(gestorIncentivos.agregarContacto(uuid, contacto));
    }

    @PatchMapping("/{uuid}/mostrarInsignias")
    public ResponseEntity<DonanteResponseDTO> cambiarInsignia(@PathVariable UUID uuid, @RequestBody Boolean mostrarInsignia) {
        return ResponseEntity.status(200).body(gestorIncentivos.cambiarMostrarInsignia(uuid, mostrarInsignia));
    }
}