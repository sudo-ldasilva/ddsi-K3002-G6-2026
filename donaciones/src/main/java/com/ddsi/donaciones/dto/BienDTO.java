package com.ddsi.donaciones.dto;

public class BienDTO {
    private final Long id;
    private final String descripcion;
    private final String foto;
    private final String subcategoria;
    private final double peso;
    private final double volumen;

    public BienDTO(Long id, String descripcion, String foto, String subcategoria, double peso, double volumen) {
        this.id = id;
        this.descripcion = descripcion;
        this.foto = foto;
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

}

