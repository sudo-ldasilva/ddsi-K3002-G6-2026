package com.ddsi.logistica.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.service.*;

@RestController
@RequestMapping("/entregas")
public class EntregaController {

    @Autowired
    private GestorRuta gestorRuta;

    @GetMapping("/{uuid}")
    public ResponseEntity<Entrega> getEntrega(@PathVariable UUID uuid) {
        Entrega entrega = gestorRuta.buscarEntrega(uuid);
        return ResponseEntity.status( (entrega == null) ? 404 : 200).body(entrega);
    }

    @PutMapping("/{uuid}/estado")
    public ResponseEntity<Entrega> cambiarEstado(@PathVariable UUID uuid, @RequestBody Estado estado) {
        Entrega entrega = gestorRuta.buscarEntrega(uuid);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(estado);

        return ResponseEntity.status(200).body(entrega);
    }

    @PutMapping("/{uuid}/foto")
    public ResponseEntity<Entrega> cambiarFoto(@PathVariable UUID uuid, @RequestBody String foto) {
        Entrega entrega = gestorRuta.buscarEntrega(uuid);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setFotoConfirmacion(foto);

        return ResponseEntity.status(200).body(entrega);
    }
}
