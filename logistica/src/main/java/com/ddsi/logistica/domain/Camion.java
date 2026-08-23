package com.ddsi.logistica.domain;

public class Camion {
    private String patente;
    private float capacidadVolumen;
    private float capacidadCarga;
    private float altura;
    private Boolean disponible;

    public Camion(String patente, float capacidadVolumen, float capacidadCarga, float altura) {
        this.patente = patente;
        this.capacidadVolumen = capacidadVolumen;
        this.capacidadCarga = capacidadCarga;
        this.altura = altura;
        this.disponible = true;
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
}
