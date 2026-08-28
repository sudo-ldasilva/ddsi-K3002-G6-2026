package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.SubcategoriaDTO;

public class Subcategoria {
    public String nombre;
    public String unidadDeConteo;
    public Categoria categoria;

    public Subcategoria(SubcategoriaDTO dto, Categoria c) {
        this(dto.getNombre(), dto.getUnidadDeConteo(), c);
    }

    public Subcategoria(String nombre, String unidadDeConteo, Categoria categoria) /*throws Exception*/ {
        // if(nombre==null) throw new Exception();
        // if(unidadDeConteo==null) throw new Exception();
        // if(categoria==null) throw new Exception();
        this.nombre = nombre;
        this.unidadDeConteo = unidadDeConteo;
        this.categoria = categoria;
    }

    public Categoria getCategoria() {
        return categoria;
    }
    public String getNombre() {
        return nombre;
    }
    public String getUnidadDeConteo() {
        return unidadDeConteo;
    }

    public SubcategoriaDTO toDto() {
        return new SubcategoriaDTO(
            nombre,
            unidadDeConteo,
            categoria.getNombre()
        );
    }
}
