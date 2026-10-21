package com.ddsi.donaciones.dto;

public class SubcategoriaResponseDTO {
    public final String nombre;
    public final String unidadDeConteo;
    public final Long categoria;

    public SubcategoriaResponseDTO(String nombre, String unidadDeConteo, Long categoria) {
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

    public Long getCategoria() {
        return categoria;
    }
}
