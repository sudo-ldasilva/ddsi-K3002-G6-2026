package com.ddsi.notificaciones.controller;

import com.ddsi.notificaciones.dto.NotificacionRequestDTO;
import com.ddsi.notificaciones.service.NotificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @PostMapping
    public ResponseEntity<Void> enviar(@RequestBody NotificacionRequestDTO request) {
        if (!notificacionService.validar(request)) {
            return ResponseEntity.badRequest().build();
        }
        notificacionService.enviar(request);
        return ResponseEntity.status(200).build();
    }

    @PostMapping("/procesar")
    public ResponseEntity<Void> forzarProcesamiento() {
        notificacionService.procesarNotificaciones();
        return ResponseEntity.status(200).build();
    }
}
