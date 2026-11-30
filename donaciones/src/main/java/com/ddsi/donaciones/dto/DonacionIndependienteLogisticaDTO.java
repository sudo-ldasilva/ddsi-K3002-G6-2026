package com.ddsi.donaciones.dto;

import java.util.UUID;

public class DonacionIndependienteLogisticaDTO {
    private UUID uuid;
    private double peso;
    private double volumen;
    private UUID uuidEntidad;
    private UUID uuidDonante;
    private String razonSocial;
    private DireccionLogisticaDTO direccionEntidad;
    private DireccionLogisticaDTO direccionDeposito;

    public DonacionIndependienteLogisticaDTO() { }

    public DonacionIndependienteLogisticaDTO(UUID uuid, double peso, double volumen, UUID uuidEntidad, UUID uuidDonante, String entidad, DireccionLogisticaDTO direccionEntidad, DireccionLogisticaDTO direccionDeposito) {
        this.uuid = uuid;
        this.peso = peso;
        this.volumen = volumen;
        this.uuidEntidad = uuidEntidad;
        this.uuidDonante = uuidDonante;
        this.razonSocial = entidad;
        this.direccionEntidad = direccionEntidad;
        this.direccionDeposito = direccionDeposito;
    }

    public UUID getUuid() {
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

    public DireccionLogisticaDTO getDireccionEntidad() {
        return direccionEntidad;
    }

    public DireccionLogisticaDTO getDireccionDeposito() {
        return direccionDeposito;
    }
}
