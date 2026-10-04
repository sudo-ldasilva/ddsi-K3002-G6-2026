package com.ddsi.donaciones.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class NotificacionLogisticaDTO {
    private final TipoNotificacion tipoNotificacion;
    private final List<UUID> donacionesIndependientes;
    private final List<String> entidadBeneficiaria;
    private final String mapa;
    private final String camion;
    private final LocalDateTime fechaHora;
    private final String justificacion;

    public NotificacionLogisticaDTO(TipoNotificacion tipoNotificacion, List<UUID> donacionesIndependientes, List<String> entidadBeneficiaria, String mapa, String camion, LocalDateTime fechaHora, String justificacion) {
        this.tipoNotificacion = tipoNotificacion;
        this.donacionesIndependientes = donacionesIndependientes;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.mapa = mapa;
        this.camion = camion;
        this.fechaHora = fechaHora;
        this.justificacion = justificacion;
    }

    public TipoNotificacion getTipoNotificacion() {
        return tipoNotificacion;
    }

    public List<UUID> getDonacionesIndependientes() {
        return donacionesIndependientes;
    }

    public List<String> getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }

    public String getMapa() {
        return mapa;
    }

    public String getCamion() {
        return camion;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getJustificacion() {
        return justificacion;
    }
}
