package com.ddsi.logistica.domain.Notificacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table
public class Notificacion {
    @Id
    private UUID uuid;

    @Transient
    private TipoNotificacion tipoNotificacion;

    @Column
    private ArrayList<UUID> donacionesIndependientes;

    @Column
    private ArrayList<String> entidadBeneficiaria;

    @Column
    private String mapa;

    @Column
    private String camion;

    @Column
    private LocalDate fechaHora;

    @Column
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
