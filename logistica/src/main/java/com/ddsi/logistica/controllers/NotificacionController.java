package com.ddsi.logistica.controllers;

import java.util.ArrayList;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.service.GestorRuta;


@RestController
@RequestMapping("/notificaciones")

public class NotificacionController {
    @Autowired
    private GestorRuta gestorRuta;

    @GetMapping
    public ResponseEntity<ArrayList<Notificacion>> leerNotificaciones() {
        return ResponseEntity.status(200).body(gestorRuta.leerNotificaciones());
    }

    @PostMapping("/entrega_EN_TRASLADO")
    public ResponseEntity<Entrega> cambiarEstadoEnTraslado(@RequestBody UUID uuidEntrega) {
        Entrega entrega = gestorRuta.buscarEntrega(uuidEntrega);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);

        return ResponseEntity.status(200).body(entrega);
    }

    @PostMapping("/entrega_ENTREGADA")
    public ResponseEntity<Entrega> cambiarEstadoEntregada(@RequestBody UUID uuidEntrega) {
        Entrega entrega = gestorRuta.buscarEntrega(uuidEntrega);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.ENTREGADA);

        return ResponseEntity.status(200).body(entrega);
    }

    @PostMapping("/entrega_NO_RECIBIDA")
    public ResponseEntity<Entrega> cambiarEstadoNoRecibida(@RequestBody UUID uuidEntrega) {
        Entrega entrega = gestorRuta.buscarEntrega(uuidEntrega);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.NO_RECIBIDA);

        return ResponseEntity.status(200).body(entrega);
    }

    @PostMapping("/entrega_PENDIENTE")
    public ResponseEntity<Entrega> cambiarEstadoPendiente(@RequestBody UUID uuidEntrega) {
        Entrega entrega = gestorRuta.buscarEntrega(uuidEntrega);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.PENDIENTE);

        return ResponseEntity.status(200).body(entrega);
    }
}
