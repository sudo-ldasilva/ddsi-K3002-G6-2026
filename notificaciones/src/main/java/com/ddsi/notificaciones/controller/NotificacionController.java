package com.ddsi.notificaciones.controller;

import com.ddsi.notificaciones.dto.NotificacionRequestDTO;
import com.ddsi.notificaciones.dto.NotificacionResponseDTO;
import com.ddsi.notificaciones.service.NotificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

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

    @GetMapping
    public ResponseEntity<List<NotificacionResponseDTO>> listar(@RequestParam UUID destinatario) {
        return ResponseEntity.ok(notificacionService.listarPorDestinatario(destinatario));
    }

    @PatchMapping("/{id}/leida")
    public ResponseEntity<Void> marcarLeida(@PathVariable UUID id) {
        notificacionService.marcarLeida(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/procesar")
    public ResponseEntity<Void> forzarProcesamiento() {
        notificacionService.procesarNotificaciones();
        return ResponseEntity.status(200).build();
    }
}
