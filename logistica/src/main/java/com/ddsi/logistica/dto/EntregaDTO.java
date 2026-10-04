package com.ddsi.logistica.dto;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Estado;

public class EntregaDTO {
    private UUID uuid;
    private ArrayList<DonacionIndependiente> donaciones;
    private String razonSocial;
    private Direccion direccionEntidad;
    private Direccion direccionDeposito;
    private float peso;
    private float volumen;
    private String fotoConfirmacion;
    private Estado estado;
    private ParadaDTO parada;

    public EntregaDTO(ArrayList<DonacionIndependiente> donaciones, String razonSocial, Direccion direccionEntidad, Direccion direccionDeposito,float peso, float volumen, Estado estado, ParadaDTO parada) {
        this.uuid = UUID.randomUUID();
        this.donaciones = donaciones;
        this.razonSocial = razonSocial;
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

    public String getFotoConfirmacion() {
        return this.fotoConfirmacion;
    }

    public void setFotoConfirmacion(String foto) {
        this.fotoConfirmacion = foto;
    }

    public Estado getEstado() {
        return estado;
    }

    public UUID getUUID() {
        return uuid;
    }

    public ArrayList<DonacionIndependiente> getDonaciones() {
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

    public Direccion getDireccionEntidad() {
        return direccionEntidad;
    }

    public Direccion getDireccionDeposito() {
        return direccionDeposito;
    }

    public void setParada(ParadaDTO parada) {
        this.parada = parada;
    }
}
