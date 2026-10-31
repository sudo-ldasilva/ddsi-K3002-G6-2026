package com.ddsi.logistica.dto;

import java.util.UUID;

public class DonacionIndependienteDTO {
    private UUID uuid;
    private float peso;
    private float volumen;
    private UUID uuidEntidad;
    private String razonSocial;
    private UUID direccionEntidad;
    private UUID direccionDeposito;

    public DonacionIndependienteDTO() { }

    public DonacionIndependienteDTO(UUID uuid, float peso, float volumen, UUID uuidEntidad, String entidad, UUID direccionEntidad, UUID direccionDeposito) {
        this.uuid = uuid;
        this.peso = peso;
        this.volumen = volumen;
        this.uuidEntidad = uuidEntidad;
        this.razonSocial = entidad;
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

    public UUID getDireccionEntidad() {
        return direccionEntidad;
    }

    public UUID getDireccionDeposito() {
        return direccionDeposito;
    }
}
