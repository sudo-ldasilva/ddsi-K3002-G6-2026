package com.ddsi.donaciones.service;

import java.util.List;

import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.dto.CategoriaRequestDTO;
import com.ddsi.donaciones.dto.CategoriaResponseDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.CategoriaYaExistenteException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CategoriaRepository;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GestorCategorias {
    private final Mapper mapper;
    private final CategoriaRepository categoriaRepository;

    @Autowired
    public GestorCategorias(Mapper mapper, CategoriaRepository categoriaRepository, SubcategoriaRepository subcategoriaRepository) {
        this.mapper = mapper;
        this.categoriaRepository = categoriaRepository;
    }

    public CategoriaResponseDTO agregarCategoria(CategoriaRequestDTO req) {
        if (categoriaRepository.existsByNombreAndActivoTrue(req.getNombre())) throw new CategoriaYaExistenteException();
        Categoria categoria = new Categoria(req.getNombre(), null, req.getEsPerecedero(), req.getEsUsable());
        return mapper.toDTO(categoriaRepository.save(categoria));
    }

    public Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id).orElseThrow(CategoriaNotFoundException::new);
    }

    public List<CategoriaResponseDTO> buscarCategorias() {
        return this.categoriaRepository.findByActivo(true).stream().map(mapper::toDTO).toList();
    }

    public CategoriaResponseDTO eliminarCategoria(Long id) {
        Categoria c = this.buscarCategoria(id);
        if (!c.getActivo()) throw new CategoriaNotFoundException();
        c.setActivo(false);
        Categoria eliminada = categoriaRepository.save(c);
        return mapper.toDTO(eliminada);
    }

    public CategoriaResponseDTO reemplazarCategoria(Long id, CategoriaRequestDTO dto) {
        Categoria cat = this.buscarCategoria(id);
        if (!cat.getActivo()) throw new CategoriaNotFoundException();

        cat.setNombre(dto.getNombre());
        cat.setEsPerecedero(dto.getEsPerecedero());
        cat.setEsUsable(dto.getEsUsable());

        Categoria guardada = categoriaRepository.save(cat);

        return mapper.toDTO(guardada);
    }

    public boolean categoriaEstaActiva(Long id) {
        return categoriaRepository.existsByIdAndActivoTrue(id);
    }
}
