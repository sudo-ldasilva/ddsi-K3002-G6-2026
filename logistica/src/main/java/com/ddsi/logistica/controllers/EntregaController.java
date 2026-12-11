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
    public ResponseEntity<EntregaDTO> agregarFoto(@PathVariable UUID uuid, @RequestBody String foto) {
        EntregaDTO entrega = gestorEntrega.agregarConfirmacionEntrega(uuid, foto);
        return ResponseEntity.status(200).body(entrega);
    }

    @PutMapping("/{uuid}/fotos")
    public ResponseEntity<EntregaDTO> agregarFotos(@PathVariable UUID uuid, @RequestBody List<String> fotos) {
        EntregaDTO entrega = gestorEntrega.agregarFotosConfirmacion(uuid, fotos);
        return ResponseEntity.status(200).body(entrega);
    }

    /*la entidad beneficiaria confirma la recepcion de la entrega para pasarla al estado de entregada*/
    @PostMapping("/{uuid}/estado/entregada")
    public ResponseEntity<EntregaDTO> cambiarEstadoEntregada(@PathVariable UUID uuid,
                                                             @RequestBody(required = false) List<String> fotos) {
        EntregaDTO entrega = gestorEntrega.registrarEntregaExitosa(uuid, fotos == null ? List.of() : fotos);
        return ResponseEntity.status(200).body(entrega);
    }

    @PostMapping("/{uuid}/estado/no_entregada")
    public ResponseEntity<EntregaDTO> cambiarEstadoNoRecibida(@PathVariable UUID uuid, @RequestBody String justificacion) {
        if (justificacion == null || justificacion.isBlank()) throw new JustificacionDeEntregaFallidaVaciaException();
        EntregaDTO entrega = gestorEntrega.registrarEntregaFallida(uuid, justificacion);
        return ResponseEntity.status(200).body(entrega);
    }
}
