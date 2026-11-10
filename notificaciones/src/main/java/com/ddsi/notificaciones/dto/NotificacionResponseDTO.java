package com.ddsi.notificaciones.dto;

import java.time.Instant;
import java.util.UUID;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;

public record NotificacionResponseDTO(
        UUID id,
        UUID destinatario,
        String mensaje,
        EstadoNotificacion estado,
        boolean leida,
        Instant fecha
) {
    public static NotificacionResponseDTO de(Notificacion n) {
        return new NotificacionResponseDTO(
                n.getUUID(),
                n.getDestinatario(),
                n.getMensaje(),
                n.getEstado(),
                n.isLeida(),
                n.getFecha()
        );
    }
}
