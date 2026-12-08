package com.ddsi.logistica.domain.Entregas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;

public class DonacionIndependiente {
    @Id
    private UUID uuid;

    private double peso;
    private double volumen;
    private String razonSocial;
    private UUID uuidEntidad;
    private UUID uuidDonante;

    @DBRef
    private Direccion direccionEntidad;

    @DBRef
    private Direccion direccionDeposito;

    public DonacionIndependiente() { }

    public DonacionIndependiente(UUID uuid, double peso, double volumen, UUID uuidEntidad, UUID uuidDonante, String razonSocialEntidad, Direccion direccionEntidad, Direccion direccionDeposito) {
        this.uuid = uuid;
        this.peso = peso;
        this.volumen = volumen;
        this.uuidEntidad = uuidEntidad;
        this.uuidDonante = uuidDonante;
        this.razonSocial = razonSocialEntidad;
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
