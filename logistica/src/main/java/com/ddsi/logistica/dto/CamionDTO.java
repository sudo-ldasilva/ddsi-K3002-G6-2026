package com.ddsi.logistica.dto;

public class CamionDTO {
    private String patente;
    private float capacidadVolumen;
    private float capacidadCarga;
    private float altura;
    private boolean disponible;
    private String email;

    public CamionDTO() { }

    public CamionDTO(String patente, float capacidadVolumen, float capacidadCarga, float altura, boolean disponible) {
        this.patente = patente;
        this.capacidadVolumen = capacidadVolumen;
        this.capacidadCarga = capacidadCarga;
        this.altura = altura;
        this.disponible = disponible;
    }

    public CamionDTO(String patente, float capacidadVolumen, float capacidadCarga, float altura, boolean disponible, String email) {
        this(patente, capacidadVolumen, capacidadCarga, altura, disponible);
        this.email = email;
    }

    /** Mail del chofer asignado al camión; null si todavía no tiene chofer. */
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
}
