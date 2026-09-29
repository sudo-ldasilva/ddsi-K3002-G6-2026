package com.ddsi.notificaciones.domain;

public enum EstadoNotificacion {
    PENDIENTE, // No se tocó la notificacion
    ENVIADA, // Enviada al servicio externo correspondiente
    RECIBIDA, // La notificación fue recibida correctamente por el destinatario
    FALLIDA // La notificación no fue recibida correctamente por el destinatario
}
