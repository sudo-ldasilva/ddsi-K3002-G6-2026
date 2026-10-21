package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.CategoriaRequestDTO;
import com.ddsi.donaciones.dto.SubcategoriaRequestDTO;
import com.ddsi.donaciones.dto.SubcategoriaResponseDTO;
import com.ddsi.donaciones.service.GestorSubcategorias;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.ddsi.donaciones.dto.CategoriaResponseDTO;
import com.ddsi.donaciones.service.GestorCategorias;

import java.util.List;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final GestorCategorias gestorCategorias;
    private final GestorSubcategorias gestorSubcategorias;

    @Autowired
    public CategoriaController(GestorCategorias gestorCategorias,  GestorSubcategorias gestorSubcategorias) {
        this.gestorCategorias = gestorCategorias;
        this.gestorSubcategorias = gestorSubcategorias;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> getCategorias() {
        return ResponseEntity.status(200).body(gestorCategorias.buscarCategorias());
    }

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> postCategoria(@RequestBody CategoriaRequestDTO dto) {
        return ResponseEntity.status(201).body(gestorCategorias.agregarCategoria(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> reemplazarCategoria(@PathVariable Long id, @RequestBody CategoriaRequestDTO dto) {
        return ResponseEntity.status(200).body(gestorCategorias.reemplazarCategoria(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> eliminarCategoria(@PathVariable Long id) {
        CategoriaResponseDTO c = gestorCategorias.eliminarCategoria(id);
        return ResponseEntity.status(200).body(c);
    }

    @PostMapping("/{id}/subcategorias")
    public ResponseEntity<SubcategoriaResponseDTO> crearSubcategoria(@PathVariable Long id, @RequestBody SubcategoriaRequestDTO dto) {
        return ResponseEntity.status(201).body(gestorSubcategorias.crearSubcategoria(id, dto));
    }

    @GetMapping("/{id}/subcategorias")
    public ResponseEntity<List<SubcategoriaResponseDTO>> getSubcategorias(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorSubcategorias.getSubcategorias(id));
    }
}
