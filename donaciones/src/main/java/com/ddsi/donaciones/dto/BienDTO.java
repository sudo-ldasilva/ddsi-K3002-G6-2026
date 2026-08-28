package com.ddsi.donaciones.dto;

public class BienDTO {
    private String descripcion;
    private String foto;
    private SubcategoriaDTO subcategoria;
    private double peso;
    private double volumen;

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
