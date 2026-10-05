package com.ddsi.logistica.domain.Camion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table
public class Camion {
    @Id
    private String patente;

    @Column
    private float capacidadVolumen;

    @Column
    private float capacidadCarga;

    @Column
    private float altura;

    @Column
    private boolean disponible;

    @Column
    private boolean dadoDeBaja; // Camion eliminado (eliminado lógico)

    public Camion() { }

    public Camion(String patente, float capacidadVolumen, float capacidadCarga, float altura, boolean disponible) {
        this.patente = patente;
        this.capacidadVolumen = capacidadVolumen;
        this.capacidadCarga = capacidadCarga;
        this.altura = altura;
        this.disponible = disponible;
        this.dadoDeBaja = false;
    }

    public String getPatente() {
        return patente;
    }

    public float getCapacidadVolumen() {
        return capacidadVolumen;
    }

    public float getCapacidadCarga() {
        return capacidadCarga;
    }

    public float getAltura() {
        return altura;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public void setCapacidadVolumen(float capacidadVolumen) {
        this.capacidadVolumen = capacidadVolumen;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setCapacidadCarga(float capacidadCarga) {
        this.capacidadCarga = capacidadCarga;
    }

    public void setAltura(float altura) {
        this.altura = altura;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public boolean getDisponible() {
        return disponible;
    }

    private boolean soportaPeso(double pesoEntrega) {
        return this.capacidadCarga >= pesoEntrega;
    }

    private boolean soportaVolumen(double volumenEntrega) {
        return capacidadVolumen >= volumenEntrega;
    }

    public boolean soportaEntrega(double pesoEntrega, double volumenEntrega) {
        return this.soportaPeso(pesoEntrega) && this.soportaVolumen(volumenEntrega);
    }

    public boolean getDadoDeBaja() {
        return this.dadoDeBaja;
    }

    public void setDadoDeBaja(boolean b) {
        this.dadoDeBaja = b;
    }
}
