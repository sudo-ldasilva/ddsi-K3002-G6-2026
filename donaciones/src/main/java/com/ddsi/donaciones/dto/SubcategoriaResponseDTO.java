package com.ddsi.donaciones.dto;

public class SubcategoriaResponseDTO {
    private final Long id;
    private final String nombre;
    private final String unidadDeConteo;
    private final Long categoria;

    public SubcategoriaResponseDTO(Long id, String nombre, String unidadDeConteo, Long categoria) {
        this.id = id;
        this.nombre = nombre;
        this.unidadDeConteo = unidadDeConteo;
        this.categoria = categoria;
    }

    public Long getId() {
        return this.id;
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
