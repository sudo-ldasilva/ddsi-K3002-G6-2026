package com.ddsi.logistica.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Estado;

public class EntregaDTO {
    private UUID uuid;
    private List<DonacionIndependiente> donaciones;
    private String razonSocial;
    private UUID uuidEntidad;
    private UUID uuidDonante;
    private UUID direccionEntidad;
    private UUID direccionDeposito;
    private float peso;
    private float volumen;
    private List<String> fotosConfirmacion = new ArrayList<>();
    private LocalDateTime fechaLimiteConfirmacion;
    private Estado estado;
    private ParadaDTO parada;

    public EntregaDTO(UUID uuid, List<DonacionIndependiente> donaciones, String razonSocial, UUID uuidEntidad, UUID uuidDonante, UUID direccionEntidad, UUID direccionDeposito,float peso, float volumen, Estado estado, ParadaDTO parada) {
        this.uuid = uuid;
        this.donaciones = donaciones;
        this.razonSocial = razonSocial;
        this.uuidEntidad = uuidEntidad;
        this.uuidDonante = uuidDonante;
        this.direccionEntidad = direccionEntidad;
        this.direccionDeposito = direccionDeposito;
        this.peso = peso;
        this.volumen = volumen;
        this.estado = estado;
        this.parada = parada;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public UUID getUuidEntidad() {
        return uuidEntidad;
    }

    public UUID getUuidDonante() {
        return uuidDonante;
    }

    public List<String> getFotosConfirmacion() {
        return this.fotosConfirmacion;
    }

    public void setFotosConfirmacion(List<String> fotos) {
        this.fotosConfirmacion = fotos == null ? new ArrayList<>() : new ArrayList<>(fotos);
    }

    public LocalDateTime getFechaLimiteConfirmacion() {
        return fechaLimiteConfirmacion;
    }

    public void setFechaLimiteConfirmacion(LocalDateTime fechaLimiteConfirmacion) {
        this.fechaLimiteConfirmacion = fechaLimiteConfirmacion;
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

    public ParadaDTO getParada() {
        return parada;
    }

    public UUID getDireccionEntidad() {
        return direccionEntidad;
    }

    public UUID getDireccionDeposito() {
        return direccionDeposito;
    }

    public void setParada(ParadaDTO parada) {
        this.parada = parada;
    }
}
