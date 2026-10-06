package com.ddsi.logistica.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;

public record NotificacionLogisticaDTO(
        TipoNotificacion tipoNotificacion,
        List<UUID> donacionesIndependientes,
        List<String> entidadBeneficiaria,
        String mapa,
        String camion,
        LocalDateTime fechaHora,
        String justificacion) {
}
