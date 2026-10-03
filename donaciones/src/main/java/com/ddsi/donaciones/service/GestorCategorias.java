package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.dto.CategoriaDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.CategoriaYaExistenteException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GestorCategorias {
    private final Mapper mapper;
    private final CategoriaRepository categoriaRepository;

    @Autowired
    public GestorCategorias(Mapper mapper,  CategoriaRepository categoriaRepository) {
        this.mapper = mapper;
        this.categoriaRepository = categoriaRepository;
    }

    public CategoriaDTO agregarCategoria(CategoriaDTO categoriaDTO) {
        if (categoriaRepository.findByNombre(categoriaDTO.getNombre()).isPresent()) throw new CategoriaYaExistenteException();
        Categoria categoria = mapper.toEntity(categoriaDTO);
        categoriaRepository.save(categoria);
        return mapper.toDTO(categoria);
    }

    public Categoria buscarCategoria(String categoriaNombre) {
        Categoria cat = categoriaRepository.findByNombre(categoriaNombre).orElse(null);
        if (cat == null) throw new CategoriaNotFoundException();
        return cat;
    }

    public ArrayList<CategoriaDTO> getCategorias() {
        return this.categoriaRepository.findAll().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public CategoriaDTO eliminarCategoria(String categoriaNombre) {
        CategoriaDTO c = mapper.toDTO(this.buscarCategoria(categoriaNombre));
        categoriaRepository.deleteByNombre(categoriaNombre);
        return c;
    }

    public CategoriaDTO reemplazarCategoria(String categoriaNombre, CategoriaDTO dto) {
        Categoria cat = this.buscarCategoria(categoriaNombre);

        cat.setSubcategorias(dto.getSubcategorias().stream().map(mapper::toEntity).collect(Collectors.toCollection(ArrayList::new)));
        cat.setEsPerecedero(dto.getEsPerecedero());
        cat.setEsUsable(dto.getEsUsable());

        return dto;
    }
}
