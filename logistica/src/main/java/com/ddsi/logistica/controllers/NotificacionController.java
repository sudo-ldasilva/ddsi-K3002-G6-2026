package com.ddsi.logistica.controllers;

import java.util.ArrayList;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
