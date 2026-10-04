package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Direccion;

import java.util.UUID;

public class DonacionIndependienteLogisticaDTO {
    private final UUID uuid;
    private final double peso;
    private final double volumen;
    private final String uuidEntidad;
    private final String razonSocial;
    private final Direccion direccionEntidad;
    private final Direccion direccionDeposito;

    public DonacionIndependienteLogisticaDTO(UUID uuid, double peso, double volumen, String uuidEntidad, String razonSocial, Direccion direccionEntidad, Direccion direccionDeposito) {
        this.uuid = uuid;
        this.peso = peso;
        this.volumen = volumen;
        this.uuidEntidad = uuidEntidad;
        this.razonSocial = razonSocial;
        this.direccionEntidad = direccionEntidad;
        this.direccionDeposito = direccionDeposito;
    }

    public UUID getUuid() {
        return uuid;
    }

    public double getPeso() {
        return peso;
    }

    public double getVolumen() {
        return volumen;
    }

    public String getUuidEntidad() {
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
