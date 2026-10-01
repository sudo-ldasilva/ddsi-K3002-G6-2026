package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class NotificacionLogisticaDTO {
    private TipoNotificacion tipoNotificacion;
    private ArrayList<UUID> donacionesIndependientes;
    private ArrayList<String> entidadBeneficiaria;
    private String mapa;
    private String camion;
    private LocalDate fechaHora;
    private String justificacion;

    public NotificacionLogisticaDTO(TipoNotificacion tipoNotificacion, ArrayList<UUID> donacionesIndependientes, ArrayList<String> entidadBeneficiaria, String mapa, String camion, LocalDate fechaHora, String justificacion) {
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

    public void setTipoNotificacion(TipoNotificacion tipoNotificacion) {
        this.tipoNotificacion = tipoNotificacion;
    }

    public ArrayList<UUID> getDonacionesIndependientes() {
        return donacionesIndependientes;
    }

    public void setDonacionesIndependientes(ArrayList<UUID> donacionesIndependientes) {
        this.donacionesIndependientes = donacionesIndependientes;
    }

    public ArrayList<String> getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }

    public void setEntidadBeneficiaria(ArrayList<String> entidadBeneficiaria) {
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

    public LocalDate getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDate fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getJustificacion() {
        return justificacion;
    }
}
