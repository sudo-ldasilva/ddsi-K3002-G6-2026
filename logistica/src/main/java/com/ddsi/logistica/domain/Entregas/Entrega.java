package com.ddsi.logistica.domain.Entregas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;

@Document(collection = "entregas")
public class Entrega {
    @Id
    private UUID uuid;

    private float peso;
    private float volumen;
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
    private Ruta ruta;

    private UUID paradaId;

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

    public Ruta getRuta() {
        return ruta;
    }

    public Parada getParada() {
        if (ruta == null || ruta.getParadas() == null) return null;
        return ruta.getParadas().stream()
                .filter(p -> p.getUuid().equals(paradaId))
                .findFirst().orElse(null);
    }

    public Direccion getDireccionEntidad() {
        return direccionEntidad;
    }

    public Direccion getDireccionDeposito() {
        return direccionDeposito;
    }

    public void asignarParada(Ruta ruta, Parada parada) {
        this.ruta = ruta;
        this.paradaId = parada.getUuid();
    }

    public LocalDateTime fechaLimiteConfirmacion() {
        Parada parada = getParada();
        if (parada == null || !parada.isVisitada()
                || parada.getFechaVisita() == null) {
            return null;
        }

        return parada.getFechaVisita().plusHours(24);
    }

    public boolean plazoDeConfirmacionVencido(LocalDateTime ahora) {
        LocalDateTime limite = fechaLimiteConfirmacion();

        return estado == Estado.EN_TRASLADO
                && limite != null
                && !ahora.isBefore(limite);
    }

    public boolean puedeConfirmarse(LocalDateTime ahora) {
        LocalDateTime limite = fechaLimiteConfirmacion();

        return estado == Estado.EN_TRASLADO
                && limite != null
                && ahora.isBefore(limite);
    }
}
