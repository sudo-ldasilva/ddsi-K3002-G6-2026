package com.ddsi.logistica.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class NotificacionLogisticaDTO {
    private String tipoNotificacion;
    private List<UUID> donacionesIndependientes;
    private List<String> entidadBeneficiaria;
    private String mapa;
    private String camion;
    private LocalDateTime fechaHora;
    private String justificacion;
    private List<String> fotos;

    public NotificacionLogisticaDTO() { }

    public NotificacionLogisticaDTO(String tipoNotificacion, List<UUID> donacionesIndependientes, List<String> entidadBeneficiaria, String mapa, String camion, LocalDateTime fechaHora, String justificacion) {
        this(tipoNotificacion, donacionesIndependientes, entidadBeneficiaria, mapa, camion, fechaHora, justificacion, null);
    }

    public NotificacionLogisticaDTO(String tipoNotificacion, List<UUID> donacionesIndependientes, List<String> entidadBeneficiaria, String mapa, String camion, LocalDateTime fechaHora, String justificacion,
                                    List<String> fotos) {
        this.fotos = fotos;
        this.tipoNotificacion = tipoNotificacion;
        this.donacionesIndependientes = donacionesIndependientes;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.mapa = mapa;
        this.camion = camion;
        this.fechaHora = fechaHora;
        this.justificacion = justificacion;
    }

    public String getTipoNotificacion() {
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

    public List<String> getFotos() {
        return fotos;
    }
}
