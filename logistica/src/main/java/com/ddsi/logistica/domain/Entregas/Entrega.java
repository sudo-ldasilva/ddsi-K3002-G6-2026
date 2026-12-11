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

@Document(collection = "entregas")
public class Entrega {
    @Id
    private UUID uuid;

    private float peso;
    private float volumen;
    private List<String> fotosConfirmacion = new ArrayList<>();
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

    public List<String> getFotosConfirmacion() {
        if (this.fotosConfirmacion == null) this.fotosConfirmacion = new ArrayList<>();
        return this.fotosConfirmacion;
    }

    public void agregarFotosConfirmacion(List<String> fotos) {
        if (fotos == null) return;
        fotos.stream()
             .filter(f -> f != null && !f.isBlank())
             .map(String::trim)
             .forEach(this.getFotosConfirmacion()::add);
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

    public LocalDateTime fechaLimiteConfirmacion() {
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
