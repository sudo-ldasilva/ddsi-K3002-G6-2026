package com.ddsi.donaciones.dto;

import java.time.LocalDate;

public class BienDTO {
    private final String descripcion;
    private final String foto;
    private final String subcategoria;
    private final double peso;
    private final double volumen;
    private final LocalDate fechaVencimiento;
    private final Boolean esUsado;

    public BienDTO(String descripcion, String foto, String subcategoria, double peso, double volumen, LocalDate fechaVencimiento, Boolean esUsado) {
        this.descripcion = descripcion;
        this.foto = foto;
        this.subcategoria = subcategoria;
        this.peso = peso;
        this.volumen = volumen;
        this.fechaVencimiento = fechaVencimiento;
        this.esUsado = esUsado;
    }

    public String getDescripcion() {
        return descripcion;
    }
    public String getFoto() {
        return foto;
    }
    public String getSubcategoria() {
        return subcategoria;
    }

    public double getPeso() {
        return peso;
    }

    public double getVolumen() {
        return volumen;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public Boolean getEsUsado() {
        return esUsado;
    }
}

