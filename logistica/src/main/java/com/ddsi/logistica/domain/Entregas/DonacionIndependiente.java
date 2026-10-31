package com.ddsi.logistica.domain.Entregas;

import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;

public class DonacionIndependiente {
    @Id
    private UUID uuid;

    private float peso;
    private float volumen;
    private String razonSocial;

    @DBRef
    private UUID uuidEntidad;

    @DBRef
    private Direccion direccionEntidad;

    @DBRef
    private Direccion direccionDeposito;

    public DonacionIndependiente() { }

    public DonacionIndependiente(float peso, float volumen, UUID uuidEntidad, String razonSocialEntidad, Direccion direccionEntidad, Direccion direccionDeposito) {
        this.uuid = UUID.randomUUID();
        this.peso = peso;
        this.volumen = volumen;
        this.uuidEntidad = uuidEntidad;
        this.razonSocial = razonSocialEntidad;
        this.direccionEntidad = direccionEntidad;
        this.direccionDeposito = direccionDeposito;
    }

    public UUID getUUID() {
        return uuid;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public float getPeso() {
        return peso;
    }

    public float getVolumen() {
        return volumen;
    }

    public UUID getUuidEntidad() {
        return uuidEntidad;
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
