package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.SubcategoriaDTO;
import com.ddsi.donaciones.service.GestorCategorias;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;

public class Subcategoria {
    public String nombre;
    public String unidadDeConteo;
    public Categoria categoria;

    public Subcategoria(SubcategoriaDTO dto) {
        this(dto.getNombre(), dto.getUnidadDeConteo(), GestorCategorias.getInstance().buscarCategoria(dto.getCategoria()));
    }

    public Subcategoria(String nombre, String unidadDeConteo, Categoria categoria) {
        if(nombre==null) throw new RuntimeException();
        if(unidadDeConteo==null) throw new RuntimeException();
        if(categoria==null) throw new RuntimeException();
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
