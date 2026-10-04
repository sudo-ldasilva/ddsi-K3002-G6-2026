package com.ddsi.donaciones.dto;

import java.util.List;

public class CategoriaDTO {
    private final Long id;
    private final String nombre;
    private final List<SubcategoriaDTO> subcategorias;
    private final boolean esPerecedero;
    private final boolean esUsable;

    public CategoriaDTO(Long id, String nombre, List<SubcategoriaDTO> subcategorias, boolean esPerecedero, boolean esUsable) {
        this.id = id;
        this.nombre = nombre;
        this.subcategorias = subcategorias;
        this.esPerecedero = esPerecedero;
        this.esUsable = esUsable;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<SubcategoriaDTO> getSubcategorias() {
        return subcategorias;
    }

    public boolean getEsPerecedero() {
        return this.esPerecedero;
    }

    public boolean getEsUsable() {
        return this.esUsable;
    }
}
