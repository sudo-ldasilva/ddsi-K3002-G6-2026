package com.ddsi.notificaciones.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;

public record NotificacionResponseDTO(
        UUID id,
        String mensaje,
        EstadoNotificacion estado,
        LocalDate fecha
) {
    public static NotificacionResponseDTO de(Notificacion n) {
        return new NotificacionResponseDTO(
                n.getUUID(),
                n.getMensaje(),
                n.getEstado(),
                n.getFecha()
        );
    }
}
