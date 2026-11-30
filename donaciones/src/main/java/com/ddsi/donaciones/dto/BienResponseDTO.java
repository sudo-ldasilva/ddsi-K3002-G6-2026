package com.ddsi.donaciones.dto;

public class BienResponseDTO {
    private final Long id;
    private final String descripcion;
    private final Long subcategoria;
    private final double peso;
    private final double volumen;

    public BienResponseDTO(Long id, String descripcion, Long subcategoria, double peso, double volumen) {
        this.id = id;
        this.descripcion = descripcion;
        this.subcategoria = subcategoria;
        this.peso = peso;
        this.volumen = volumen;
    }

    public Long getId() {
        return id;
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
