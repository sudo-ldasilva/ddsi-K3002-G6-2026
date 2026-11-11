package com.ddsi.donaciones.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.NotificacionDispatcherService;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private NotificacionDispatcherService notificacionDispatcherService;

    @Autowired
    private GestorDonaciones gestorDonaciones;

    public TestController() {
    }

    // TODO Para saltarnos el cron
    @PostMapping("/enviarDonacionesAsignadas")
    public ResponseEntity<String> nada() {
        gestorDonaciones.enviarDonacionesAsignadas();
        return ResponseEntity.status(200).body("Todo joyita");
    }

}
