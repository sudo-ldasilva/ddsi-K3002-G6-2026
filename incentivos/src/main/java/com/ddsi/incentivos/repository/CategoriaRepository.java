package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Categoria;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class CategoriaRepository {
    private ArrayList<Categoria> categorias;

    public CategoriaRepository() {
        categorias = new ArrayList<>();
    }

    public ArrayList<Categoria> getCategorias() {
        return categorias;
    }

    public Categoria getCategoria(String nombre) {
        return categorias.stream().filter(categoria -> categoria.getNombre().equals(nombre)).findFirst().orElse(null);
    }

    public void guardarCategoria(Categoria categoria) {
        categorias.add(categoria);
    }

    public Categoria borrarCategoria(String nombre) {
        Categoria eliminada = getCategoria(nombre);
        return categorias.remove(eliminada)? eliminada : null;
    }
}
