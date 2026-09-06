package com.ddsi.donaciones.dto;

public class SubcategoriaDTO {
    public String nombre;
    public String unidadDeConteo;
    public String categoria;

    public SubcategoriaDTO(String nombre, String unidadDeConteo, String categoria) {
        this.nombre = nombre;
        this.unidadDeConteo = unidadDeConteo;
        this.categoria = categoria;
    }

    public String getNombre() {
        return nombre;
    }
    public String getUnidadDeConteo() {
        return unidadDeConteo;
    }

    public String getCategoria() {
        return categoria;
    }
}
