package com.ddsi.notificaciones.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotificacionNotFoundException extends RuntimeException {
    public NotificacionNotFoundException() {
        super("Notificación no encontrada");
    }
}
