package com.ddsi.donaciones.dto;

public class SubcategoriaDTO {
    public final Long id;
    public final String nombre;
    public final String unidadDeConteo;
    public final String categoria;

    public SubcategoriaDTO(Long id,String nombre, String unidadDeConteo, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.unidadDeConteo = unidadDeConteo;
        this.categoria = categoria;
    }

    public Long getId() {
        return id;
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
