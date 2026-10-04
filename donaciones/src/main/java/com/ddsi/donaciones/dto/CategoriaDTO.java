package com.ddsi.donaciones.dto;

import java.util.List;

public class CategoriaDTO {
    private final String nombre;
    private final List<SubcategoriaDTO> subcategorias;
    private final boolean esPerecedero;
    private final boolean esUsable;

    public CategoriaDTO(String nombre, List<SubcategoriaDTO> subcategorias, boolean esPerecedero, boolean esUsable) {
        this.nombre = nombre;
        this.subcategorias = subcategorias;
        this.esPerecedero = esPerecedero;
        this.esUsable = esUsable;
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
