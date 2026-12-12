package com.ddsi.donaciones.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class NotificacionLogisticaDTO {
    private TipoNotificacion tipoNotificacion; //TODO Revisar que no rompa el cron que pide las notificaciones a logistica, sino cambiarlo de vuelta a String
    private List<UUID> donacionesIndependientes;
    private List<String> entidadBeneficiaria;
    private String mapa;
    private String camion;
    private LocalDateTime fechaHora;
    private String justificacion;
    /** Solo ENTREGA_EXITOSA: fotos de la recepción, con las que se arma el comprobante de entrega. */
    private List<String> fotos;

    public NotificacionLogisticaDTO() { }

    public NotificacionLogisticaDTO(TipoNotificacion tipoNotificacion, List<UUID> donacionesIndependientes, List<String> entidadBeneficiaria, String mapa, String camion, LocalDateTime fechaHora, String justificacion) {
        this(tipoNotificacion, donacionesIndependientes, entidadBeneficiaria, mapa, camion, fechaHora, justificacion, null);
    }

    public NotificacionLogisticaDTO(TipoNotificacion tipoNotificacion, List<UUID> donacionesIndependientes, List<String> entidadBeneficiaria, String mapa, String camion, LocalDateTime fechaHora, String justificacion,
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

    public List<String> getFotos() {
        return fotos;
    }
}
