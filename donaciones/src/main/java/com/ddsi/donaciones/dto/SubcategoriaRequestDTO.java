package com.ddsi.donaciones.dto;

public class SubcategoriaRequestDTO {
    public final String nombre;
    public final String unidadDeConteo;

    public SubcategoriaRequestDTO(String nombre, String unidadDeConteo) {
        this.nombre = nombre;
        this.unidadDeConteo = unidadDeConteo;
    }

    public String getNombre() {
        return nombre;
    }
    public String getUnidadDeConteo() {
        return unidadDeConteo;
    }

}
