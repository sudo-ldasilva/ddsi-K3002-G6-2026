package com.ddsi.donaciones.dto;

import java.util.List;

//GET categorias -> cat1/cat2
//GET categorias/cat2/subcategorias

public class CategoriaResponseDTO {
    private final Long id;
    private final String nombre;
    private final boolean esPerecedero;
    private final boolean esUsable;

    public CategoriaResponseDTO(Long id, String nombre, boolean esPerecedero, boolean esUsable) {
        this.id = id;
        this.nombre = nombre;
        this.esPerecedero = esPerecedero;
        this.esUsable = esUsable;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean getEsPerecedero() {
        return this.esPerecedero;
    }

    public boolean getEsUsable() {
        return this.esUsable;
    }
}
