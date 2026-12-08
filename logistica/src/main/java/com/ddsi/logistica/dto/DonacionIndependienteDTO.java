package com.ddsi.logistica.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

import com.ddsi.logistica.domain.Entregas.Direccion;

public class DonacionIndependienteDTO {
    private UUID uuid;
    private double peso;
    private double volumen;
    private UUID uuidEntidad;
    private UUID uuidDonante;
    private String razonSocial;
    private Direccion direccionEntidad;
    private Direccion direccionDeposito;

    public DonacionIndependienteDTO() { }

    public DonacionIndependienteDTO(UUID uuid, double peso, double volumen, UUID uuidEntidad, UUID uuidDonante, String entidad, Direccion direccionEntidad, Direccion direccionDeposito) {
        this.uuid = uuid;
        this.peso = peso;
        this.volumen = volumen;
        this.uuidEntidad = uuidEntidad;
        this.uuidDonante = uuidDonante;
        this.razonSocial = entidad;
        this.direccionEntidad = direccionEntidad;
        this.direccionDeposito = direccionDeposito;
    }

    @JsonProperty("uuid")
    public UUID getUUID() {
        return uuid;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public double getPeso() {
        return peso;
    }

    public double getVolumen() {
        return volumen;
    }

    public UUID getUuidEntidad() {
        return uuidEntidad;
    }

    public UUID getUuidDonante() {
        return uuidDonante;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public Direccion getDireccionEntidad() {
        return direccionEntidad;
    }

    public Direccion getDireccionDeposito() {
        return direccionDeposito;
    }
}
