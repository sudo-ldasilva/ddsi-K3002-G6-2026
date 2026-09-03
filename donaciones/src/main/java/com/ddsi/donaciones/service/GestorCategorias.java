package com.ddsi.donaciones.service;

import java.util.ArrayList;
import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.CategoriaYaExistenteException;

public class GestorCategorias {
    private static GestorCategorias gestorCategorias = null;
    private ArrayList<Categoria> categorias;

    private GestorCategorias() {
        categorias = new ArrayList<>();
    }

    public static GestorCategorias getInstance() {
        if (gestorCategorias == null) gestorCategorias = new GestorCategorias();
        return gestorCategorias;
    }

    public void agregarCategoria(Categoria categoria) throws CategoriaYaExistenteException {
        if (categorias.contains(categoria)) throw new CategoriaYaExistenteException();
        categorias.add(categoria);
    }

    public Categoria buscarCategoria(String categoriaNombre) throws CategoriaNotFoundException {
        Categoria cat = categorias.stream().filter(c -> c.getNombre().equals(categoriaNombre)).findFirst().orElse(null);
        if (cat == null) throw new CategoriaNotFoundException();
        return cat;
    }

    public ArrayList<Categoria> getCategorias() {
        return this.categorias;
    }

    public Categoria eliminarCategoria(String categoriaNombre) throws CategoriaNotFoundException {
        Categoria c = buscarCategoria(categoriaNombre);
        return categorias.remove(c) ? c : null;
    }
}
