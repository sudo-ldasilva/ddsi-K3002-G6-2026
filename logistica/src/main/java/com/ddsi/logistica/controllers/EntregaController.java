package com.ddsi.logistica.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.errors.JustificacionDeEntregaFallidaVaciaException;
import com.ddsi.logistica.service.*;

@RestController
@RequestMapping("/entregas")
public class EntregaController {

    @Autowired
    private GestorEntrega gestorEntrega;

    // GET /entregas?estado=EN_TRASLADO&razonSocial=abc&patente=AB123CD
    @GetMapping
    public ResponseEntity<List<EntregaDTO>> getEntregas(
            @RequestParam(required = false) Estado estado,
            @RequestParam(required = false) UUID entidad,
            @RequestParam(required = false) String patente) {
        List<EntregaDTO> entregas = gestorEntrega.buscarEntregas(estado, entidad, patente);
        return ResponseEntity.status(200).body(entregas);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<EntregaDTO> getEntrega(@PathVariable UUID uuid) {
        EntregaDTO entrega = gestorEntrega.buscarEntrega(uuid);
        return ResponseEntity.status(200).body(entrega);
    }

    @PutMapping("/{uuid}/foto")
    public ResponseEntity<EntregaDTO> cambiarFoto(@PathVariable UUID uuid, @RequestBody String foto) {
        EntregaDTO entrega = gestorEntrega.agregarConfirmacionEntrega(uuid, foto);
        return ResponseEntity.status(200).body(entrega);
    }

    @PostMapping("/{uuid}/estado/entregada")
    public ResponseEntity<EntregaDTO> cambiarEstadoEntregada(@PathVariable UUID uuid) {
        EntregaDTO entrega = gestorEntrega.registrarEntregaExitosa(uuid);
        return ResponseEntity.status(200).body(entrega);
    }

    @PostMapping("/{uuid}/estado/no_entregada")
    public ResponseEntity<EntregaDTO> cambiarEstadoNoRecibida(@PathVariable UUID uuid, @RequestBody String justificacion) {
        if (justificacion == null || justificacion.isBlank()) throw new JustificacionDeEntregaFallidaVaciaException();
        EntregaDTO entrega = gestorEntrega.registrarEntregaFallida(uuid, justificacion);
        return ResponseEntity.status(200).body(entrega);
    }
}
