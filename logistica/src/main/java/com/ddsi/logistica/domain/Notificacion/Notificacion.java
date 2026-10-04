package com.ddsi.logistica.domain.Notificacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import org.springframework.data.annotation.Id;

@Document(collection = "notificaciones")
public class Notificacion {
    @Id
    private UUID uuid;

    @Enumerated(EnumType.STRING)
    @Column
    private TipoNotificacion tipoNotificacion;

    private ArrayList<UUID> donacionesIndependientes;
    private ArrayList<String> entidadBeneficiaria;
    private String mapa;
    private String camion;
    private LocalDate fechaHora;
    private String justificacion;

    public Notificacion(TipoNotificacion tipoNotificacion, ArrayList<UUID> donacionesIndependientes, ArrayList<String> entidadBeneficiaria, String mapa, String camion, LocalDate fechaHora,  String justificacion) {
        this.uuid = UUID.randomUUID();
        this.tipoNotificacion = tipoNotificacion;
        this.donacionesIndependientes = donacionesIndependientes;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.mapa = mapa;
        this.camion = camion;
        this.fechaHora = fechaHora;
        this.justificacion = justificacion;
    }

    public UUID getUUID() {
        return this.uuid;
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
