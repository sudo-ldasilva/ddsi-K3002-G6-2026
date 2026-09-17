package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.dto.CategoriaDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.CategoriaYaExistenteException;
import org.springframework.stereotype.Service;

@Service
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

    public void agregarCategoria(CategoriaDTO categoriaDTO) {
        Categoria categoria = new Categoria(categoriaDTO);
        ArrayList<Subcategoria> ss = categoriaDTO.getSubcategorias().stream().map(s -> new Subcategoria(s)).collect(Collectors.toCollection(ArrayList::new));
        categoria.setSubcategorias(ss);
        if (categorias.contains(categoria)) throw new CategoriaYaExistenteException();
        categorias.add(categoria);
    }

    //Deberia retornar el DTO? No hay un endpoint para buscar una categoria en particular por ahora, pero capaz se necesita para el front
    public Categoria buscarCategoria(String categoriaNombre) {
        Categoria cat = categorias.stream().filter(c -> c.getNombre().equals(categoriaNombre)).findFirst().orElse(null);
        if (cat == null) throw new CategoriaNotFoundException();
        return cat;
    }

    public ArrayList<CategoriaDTO> getCategorias() {
        return this.categorias.stream().map(c -> c.toDto()).collect(Collectors.toCollection(ArrayList::new));
    }

    public CategoriaDTO eliminarCategoria(String categoriaNombre) {
        Categoria c = buscarCategoria(categoriaNombre);
        return categorias.remove(c) ? c.toDto() : null;
    }

    public CategoriaDTO reemplazarCategoria(String categoriaNombre, CategoriaDTO dto) {
        Categoria cat = buscarCategoria(categoriaNombre);

        cat.setNombre(dto.getNombre());
        cat.setSubcategorias(dto.getSubcategorias().stream().map(s -> new Subcategoria(s)).collect(Collectors.toCollection(ArrayList::new)));
        cat.setPerecedero(dto.getEsPerecedero());
        cat.setUsable(dto.getEsUsable());

        return cat.toDto();
    }
}
