package com.ddsi.logistica.domain.Entregas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.ddsi.logistica.domain.Rutas.Parada;

@Document(collection = "entregas")
public class Entrega {
    @Id
    private UUID uuid;

    private float peso;
    private float volumen;
    private String fotoConfirmacion;
    private List<DonacionIndependiente> donaciones;
    private String razonSocial;
    private UUID uuidEntidad;
    private UUID uuidDonante;

    private Estado estado;

    @DBRef
    private Direccion direccionEntidad;

    @DBRef
    private Direccion direccionDeposito;

    @DBRef
    private Parada parada;

    public Entrega() { }

    public Entrega(List<DonacionIndependiente> donaciones, String razonSocial, UUID uuidEntidad, UUID uuidDonante, Direccion direccionEntidad, Direccion direccionDeposito,float peso, float volumen) {
        this.uuid = UUID.randomUUID();
        this.donaciones = donaciones;
        this.razonSocial = razonSocial;
        this.uuidEntidad = uuidEntidad;
        this.uuidDonante = uuidDonante;
        this.direccionEntidad = direccionEntidad;
        this.direccionDeposito = direccionDeposito;
        this.peso = peso;
        this.volumen = volumen;
        this.estado = Estado.PENDIENTE;
        this.parada = null;
    }

    public UUID getUuidEntidad() {
        return this.uuidEntidad;
    }

    public UUID getUuidDonante() {
        return this.uuidDonante;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getFotoConfirmacion() {
        return this.fotoConfirmacion;
    }

    public void setFotoConfirmacion(String foto) {
        this.fotoConfirmacion = foto;
    }

    public Estado getEstado() {
        return estado;
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return uuid;
    }

    public List<DonacionIndependiente> getDonaciones() {
        return donaciones;
    }

    public float getPeso() {
        return peso;
    }

    public float getVolumen() {
        return volumen;
    }

    public void setEstadoEntrega(Estado estadoEntrega) {
        this.estado = estadoEntrega;
    }

    public Parada getParada() {
        return parada;
    }

    public Direccion getDireccionEntidad() {
        return direccionEntidad;
    }

    public Direccion getDireccionDeposito() {
        return direccionDeposito;
    }

    public void setParada(Parada parada) {
        this.parada = parada;
    }
}
