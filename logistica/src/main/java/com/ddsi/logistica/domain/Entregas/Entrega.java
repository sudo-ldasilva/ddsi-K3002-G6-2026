package com.ddsi.logistica.domain.Entregas;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Rutas.Parada;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table
public class Entrega {
    @Id
    private UUID uuid;

    @OneToMany
    private ArrayList<DonacionIndependiente> donaciones;

    @Column
    private String razonSocial;

    @ManyToOne
    private Direccion direccionEntidad;

    @ManyToOne
    private Direccion direccionDeposito;

    @Column
    private float peso;

    @Column
    private float volumen;

    @Column
    private String fotoConfirmacion;

    @Enumerated(EnumType.STRING)
    @Column
    private Estado estado;

    @OneToOne
    private Parada parada;

    public Entrega() { }

    public Entrega(ArrayList<DonacionIndependiente> donaciones, String razonSocial, Direccion direccionEntidad, Direccion direccionDeposito,float peso, float volumen) {
        this.uuid = UUID.randomUUID();
        this.donaciones = donaciones;
        this.razonSocial = razonSocial;
        this.direccionEntidad = direccionEntidad;
        this.direccionDeposito = direccionDeposito;
        this.peso = peso;
        this.volumen = volumen;
        this.estado = Estado.PENDIENTE;
        this.parada = null;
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
