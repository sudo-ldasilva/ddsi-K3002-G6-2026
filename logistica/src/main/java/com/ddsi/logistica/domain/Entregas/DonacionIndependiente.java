package com.ddsi.logistica.domain.Entregas;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// TODO Falta hacerle el save
@Entity
@Table
public class DonacionIndependiente {
    @Id
    private UUID uuid;

    @Column
    private float peso;

    @Column
    private float volumen;

    @Column
    private UUID uuidEntidad;

    @Column
    private String razonSocial;

    @ManyToOne
    private Direccion direccionEntidad;

    @ManyToOne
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
