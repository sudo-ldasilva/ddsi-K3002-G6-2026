package com.ddsi.donaciones.dto;

public class CategoriaRequestDTO {
    private final String nombre;
    private final boolean esPerecedero;
    private final boolean esUsable;

    public CategoriaRequestDTO(String nombre, boolean esPerecedero, boolean esUsable) {
        this.nombre = nombre;
        this.esPerecedero = esPerecedero;
        this.esUsable = esUsable;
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
