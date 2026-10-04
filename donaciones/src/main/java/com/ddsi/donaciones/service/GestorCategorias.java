package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.dto.CategoriaDTO;
import com.ddsi.donaciones.dto.SubcategoriaDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.CategoriaYaExistenteException;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;
import com.ddsi.donaciones.errors.SubcategoriaYaExistenteException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CategoriaRepository;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GestorCategorias {
    private final Mapper mapper;
    private final CategoriaRepository categoriaRepository;
    private final SubcategoriaRepository subcategoriaRepository;

    @Autowired
    public GestorCategorias(Mapper mapper, CategoriaRepository categoriaRepository, SubcategoriaRepository subcategoriaRepository) {
        this.mapper = mapper;
        this.categoriaRepository = categoriaRepository;
        this.subcategoriaRepository = subcategoriaRepository;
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

    public List<CategoriaDTO> getCategorias() {
        return this.categoriaRepository.findAll().stream().map(mapper::toDTO).toList();
    }

    public CategoriaDTO eliminarCategoria(String categoriaNombre) {
        CategoriaDTO c = mapper.toDTO(this.buscarCategoria(categoriaNombre));
        categoriaRepository.deleteByNombre(categoriaNombre);
        return c;
    }

    public CategoriaDTO reemplazarCategoria(String categoriaNombre, CategoriaDTO dto) {
        Categoria cat = this.buscarCategoria(categoriaNombre);

        //Elimino las subcategorias persistidas que no forman parte del DTO
        cat.getSubcategorias().removeIf(s -> dto.getSubcategorias().stream().noneMatch(sdto ->sdto.getId()!=null && sdto.getId().equals(s.getId())));

        //Agrego/Actualizo las subcategorias del DTO
        for (SubcategoriaDTO subDTO : dto.getSubcategorias()) {
            if(subDTO.getId() == null){
                if(subcategoriaRepository.existsByNombre(subDTO.getNombre())) throw new SubcategoriaYaExistenteException();
                Subcategoria nueva = mapper.toEntity(subDTO);
                nueva.setCategoria(cat);
                cat.getSubcategorias().add(nueva);
            } else {
                Subcategoria existente = cat.getSubcategorias().stream().filter(s -> s.getId().equals(subDTO.getId())).findFirst().orElseThrow(SubcategoriaNotFoundException::new);
                existente.setNombre(subDTO.getNombre());
                existente.setUnidadDeConteo(subDTO.getUnidadDeConteo());
            }
        }
        cat.setEsPerecedero(dto.getEsPerecedero());
        cat.setEsUsable(dto.getEsUsable());

        Categoria guardada = categoriaRepository.save(cat);

        return mapper.toDTO(guardada);
    }
}
