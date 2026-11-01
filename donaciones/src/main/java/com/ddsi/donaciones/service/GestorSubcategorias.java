package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.dto.SubcategoriaRequestDTO;
import com.ddsi.donaciones.dto.SubcategoriaResponseDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;
import com.ddsi.donaciones.errors.SubcategoriaYaExistenteException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestorSubcategorias {
    private Mapper mapper;
    private SubcategoriaRepository subcategoriaRepository;
    private GestorCategorias gestorCategorias;

    public GestorSubcategorias(Mapper mapper, SubcategoriaRepository subcategoriaRepository, GestorCategorias gestorCategorias) {
        this.mapper = mapper;
        this.subcategoriaRepository = subcategoriaRepository;
        this.gestorCategorias = gestorCategorias;
    }

    @Transactional
    public SubcategoriaResponseDTO crearSubcategoria(Long id, SubcategoriaRequestDTO req) {
        Categoria categoria = gestorCategorias.buscarCategoria(id);
        if (!categoria.getActivo()) throw new CategoriaNotFoundException();
        if(subcategoriaRepository.existsByNombre(req.getNombre())) throw new SubcategoriaYaExistenteException();
        Subcategoria subcategoria = new Subcategoria(req.getNombre(), req.getUnidadDeConteo(), categoria);
        subcategoriaRepository.save(subcategoria);
        categoria.agregarSubcategoria(subcategoria);
        return mapper.toDTO(subcategoria);
    }

    public SubcategoriaResponseDTO eliminarSubcategoria(Long id) {
        Subcategoria subcategoria = subcategoriaRepository.findById(id).orElseThrow(SubcategoriaNotFoundException::new);
        subcategoria.setActivo(false);
        return mapper.toDTO(subcategoriaRepository.save(subcategoria));
    }

    public List<SubcategoriaResponseDTO> getSubcategorias(Long id) {
        if (!gestorCategorias.categoriaEstaActiva(id)) throw new CategoriaNotFoundException();
        return subcategoriaRepository.findByActivoAndCategoria_Id(true, id).stream().map(s -> mapper.toDTO(s)).toList();
    }
}
