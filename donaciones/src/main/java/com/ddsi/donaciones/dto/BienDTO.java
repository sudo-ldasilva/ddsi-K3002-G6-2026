package com.ddsi.donaciones.dto;

public class BienDTO {
    private final Long id;
    private final String descripcion;
    private final String foto;
    private final Long subcategoria;
    private final double peso;
    private final double volumen;
    private final Boolean activo;

    public BienDTO(Long id, String descripcion, String foto, Long subcategoria, double peso, double volumen, Boolean activo) {
        this.id = id;
        this.descripcion = descripcion;
        this.foto = foto;
        this.subcategoria = subcategoria;
        this.peso = peso;
        this.volumen = volumen;
        this.activo = activo;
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
    public Long getSubcategoria() {
        return subcategoria;
    }

    public double getPeso() {
        return peso;
    }

    public double getVolumen() {
        return volumen;
    }

    public Boolean getActivo() {
        return activo;
    }
}

