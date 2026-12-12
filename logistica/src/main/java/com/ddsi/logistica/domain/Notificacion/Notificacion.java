package com.ddsi.logistica.domain.Notificacion;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.mongodb.core.mapping.Document;

import org.springframework.data.annotation.Id;

@Document(collection = "notificaciones")
public class Notificacion {
    @Id
    private UUID uuid;

    private TipoNotificacion tipoNotificacion;
    private List<UUID> donacionesIndependientes;
    private List<String> entidadBeneficiaria;
    private String mapa;
    private String camion;
    private LocalDateTime fechaHora;
    private String justificacion;
    /** Solo ENTREGA_EXITOSA: fotos de la recepción (pasamanos hacia donaciones, que arma el comprobante). */
    private List<String> fotos;

    public Notificacion(TipoNotificacion tipoNotificacion, List<UUID> donacionesIndependientes, List<String> entidadBeneficiaria, String mapa, String camion, LocalDateTime fechaHora,  String justificacion) {
        this(tipoNotificacion, donacionesIndependientes, entidadBeneficiaria, mapa, camion, fechaHora, justificacion, null);
    }

    public Notificacion(TipoNotificacion tipoNotificacion, List<UUID> donacionesIndependientes, List<String> entidadBeneficiaria, String mapa, String camion, LocalDateTime fechaHora,  String justificacion,
                        List<String> fotos) {
        this.fotos = fotos;
        this.uuid = UUID.randomUUID();
        this.tipoNotificacion = tipoNotificacion;
        this.donacionesIndependientes = donacionesIndependientes;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.mapa = mapa;
        this.camion = camion;
        this.fechaHora = fechaHora;
        this.justificacion = justificacion;
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.uuid;
    }

    public TipoNotificacion getTipoNotificacion() {
        return tipoNotificacion;
    }

    public void setTipoNotificacion(TipoNotificacion tipoNotificacion) {
        this.tipoNotificacion = tipoNotificacion;
    }

    public List<UUID> getDonacionesIndependientes() {
        return donacionesIndependientes;
    }

    public void setDonacionesIndependientes(List<UUID> donacionesIndependientes) {
        this.donacionesIndependientes = donacionesIndependientes;
    }

    public List<String> getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }

    public void setEntidadBeneficiaria(List<String> entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }

    public String getMapa() {
        return mapa;
    }

    public void setMapa(String mapa) {
        this.mapa = mapa;
    }

    public String getCamion() {
        return camion;
    }

    public void setCamion(String camion) {
        this.camion = camion;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }

    public List<String> getFotos() {
        return fotos;
    }

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }
}
