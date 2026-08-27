package com.ddsi.logistica.domain;

public class Camion {
    private String patente;
    private float capacidadVolumen;
    private float capacidadCarga;
    private float altura;
    private boolean disponible;

    public Camion() { }

    public Camion(String patente, float capacidadVolumen, float capacidadCarga, float altura, boolean disponible) {
        this.patente = patente;
        this.capacidadVolumen = capacidadVolumen;
        this.capacidadCarga = capacidadCarga;
        this.altura = altura;
        this.disponible = disponible;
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
        System.out.println("Soporta peso: " + (capacidadCarga >= pesoEntrega)); // TODO Borrar
        return this.capacidadCarga >= pesoEntrega;
    }

    private boolean soportaVolumen(double volumenEntrega) {
        System.out.println("Soporta volumen: " + (capacidadVolumen >= volumenEntrega)); // TODO Borrar
        return capacidadVolumen >= volumenEntrega;
    }

    public boolean soportaEntrega(double pesoEntrega, double volumenEntrega) {
        return this.soportaPeso(pesoEntrega) && this.soportaVolumen(volumenEntrega);
    }
}
