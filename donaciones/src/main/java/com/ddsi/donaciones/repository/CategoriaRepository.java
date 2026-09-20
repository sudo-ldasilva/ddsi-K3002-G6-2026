package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Categoria;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class CategoriaRepository {
    private ArrayList<Categoria> categorias;

    public CategoriaRepository() {
        this.categorias = new ArrayList<>();
    }

    public ArrayList<Categoria> getCategorias() {
        return categorias;
    }

    public Categoria buscarCategoria(String nombre) {
        return categorias.stream().filter(c -> c.getNombre().equals(nombre)).findFirst().orElse(null);
    }

    public void guardarCategoria(Categoria cat) {
        Categoria guardada =  this.buscarCategoria(cat.getNombre());
        if(guardada == null){
            categorias.add(cat);
        } else {
            int indice = categorias.indexOf(guardada);
            categorias.set(indice, cat);
        }
    }

    public Categoria eliminarCategoria(String nombre) {
        Categoria eliminada =  this.buscarCategoria(nombre);
        return categorias.remove(eliminada) ? eliminada : null;
    }
}
