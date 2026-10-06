package com.ddsi.donaciones.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.service.NotificacionDispatcherService;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private NotificacionDispatcherService notificacionDispatcherService;

    public TestController() {
    }

    // TODO Test
    @PostMapping
    public ResponseEntity<String> getRanking() {
        ArrayList<Contacto> cs = new ArrayList<>();
        cs.add(new Contacto("ldasilva@frba.utn.edu.ar", "MAIL"));
        notificacionDispatcherService.notificar(
            cs,
            "Bueeeeenas, te estoy mandando un mensaje desde Donaciones, mediante Notificaciones :). Voy a llorar si funciona"
        );
        return ResponseEntity.status(200).body("Todo joya");
    }

}
