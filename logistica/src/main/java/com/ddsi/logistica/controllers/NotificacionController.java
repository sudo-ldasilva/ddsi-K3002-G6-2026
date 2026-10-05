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
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.NotificacionEntregaNoRecibidaDTO;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.service.GestorRuta;


@RestController
@RequestMapping("/notificaciones")

public class NotificacionController {

    // TODO Moverlo al gestor, no corresponde al controller
    @Autowired
    private Mapper mapper;

    @Autowired
    private GestorRuta gestorRuta;

    @GetMapping
    public ResponseEntity<ArrayList<Notificacion>> leerNotificaciones() {
        return ResponseEntity.status(200).body(gestorRuta.leerNotificaciones());
    }

    @PostMapping("/entrega_EN_TRASLADO")
    public ResponseEntity<EntregaDTO> cambiarEstadoEnTraslado(@RequestBody UUID uuidEntrega) {
        Entrega entrega = gestorRuta.buscarEntrega(uuidEntrega);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);
        gestorRuta.registrarInicioDeRuta(entrega.getParada().getRuta()); // TODO Esto puede generar que se creen muchas notificaciones de inicio de ruta

        return ResponseEntity.status(200).body(mapper.toDTO(entrega));
    }

    @PostMapping("/entrega_ENTREGADA")
    public ResponseEntity<EntregaDTO> cambiarEstadoEntregada(@RequestBody UUID uuidEntrega) {
        Entrega entrega = gestorRuta.buscarEntrega(uuidEntrega);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.ENTREGADA);
        gestorRuta.registrarEntregaExitosa(entrega);

        return ResponseEntity.status(200).body(mapper.toDTO(entrega));
    }

    @PostMapping("/entrega_NO_RECIBIDA")
    public ResponseEntity<EntregaDTO> cambiarEstadoNoRecibida(@RequestBody NotificacionEntregaNoRecibidaDTO n) {
        Entrega entrega = gestorRuta.buscarEntrega(n.getUuidEntrega());
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.NO_RECIBIDA);
        gestorRuta.registrarEntregaFallida(entrega, n.getJustificacion());

        return ResponseEntity.status(200).body(mapper.toDTO(entrega));
    }

    @PostMapping("/entrega_PENDIENTE")
    public ResponseEntity<EntregaDTO> cambiarEstadoPendiente(@RequestBody UUID uuidEntrega) {
        Entrega entrega = gestorRuta.buscarEntrega(uuidEntrega);
        if (entrega == null) return ResponseEntity.status(404).body(null);
        entrega.setEstadoEntrega(Estado.PENDIENTE);

        return ResponseEntity.status(200).body(mapper.toDTO(entrega));
    }
}
