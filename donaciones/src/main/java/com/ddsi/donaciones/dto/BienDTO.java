package com.ddsi.donaciones.dto;

public class BienDTO {
    private final String descripcion;
    private final String foto;
    private final SubcategoriaDTO subcategoria;
    private final double peso;
    private final double volumen;

    public BienDTO(String descripcion, String foto, SubcategoriaDTO subcategoria, double peso, double volumen) {
        this.descripcion = descripcion;
        this.foto = foto;
        this.subcategoria = subcategoria;
        this.peso = peso;
        this.volumen = volumen;
    }

    public String getDescripcion() {
        return descripcion;
    }
    public String getFoto() {
        return foto;
    }
    public SubcategoriaDTO getSubcategoria() {
        return subcategoria;
    }

    public double getPeso() {
        return peso;
    }

    public double getVolumen() {
        return volumen;
    }
}
