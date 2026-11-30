package com.ddsi.donaciones.dto;

public class BienRequestDTO {
    private final String descripcion;
    private final Long subcategoria;
    private final double peso;
    private final double volumen;

    public BienRequestDTO(String descripcion, Long subcategoria, double peso, double volumen) {
        this.descripcion = descripcion;
        this.subcategoria = subcategoria;
        this.peso = peso;
        this.volumen = volumen;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Long getSubcategoria() {
        return subcategoria;
    }

    public double getPeso() {
        return peso;
    }

    public double getVolumen() {
        return volumen;
    }
}
