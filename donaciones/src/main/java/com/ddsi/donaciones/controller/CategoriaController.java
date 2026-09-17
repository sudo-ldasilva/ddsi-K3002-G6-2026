package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.stream.Collectors;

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

import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.dto.CategoriaDTO;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.service.GestorCategorias;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private GestorCategorias gestorCategorias;

    @GetMapping
    public ResponseEntity<ArrayList<CategoriaDTO>> getCategorias() {
        return ResponseEntity.status(200).body(gestorCategorias.getCategorias());
    }

    @PostMapping
    public ResponseEntity<CategoriaDTO> postCategoria(@RequestBody CategoriaDTO dto) {
        gestorCategorias.agregarCategoria(dto);
        return ResponseEntity.status(201).body(dto);
    }

    @PutMapping("/{nombre}")
    public ResponseEntity<CategoriaDTO> reemplazarCategoria(@PathVariable String nombre, @RequestBody CategoriaDTO dto) {
        return ResponseEntity.status(200).body(gestorCategorias.reemplazarCategoria(nombre, dto));
    }

    @DeleteMapping("/{nombre}")
    public ResponseEntity<CategoriaDTO> eliminarCategoria(@PathVariable String nombre) {
        CategoriaDTO c = gestorCategorias.eliminarCategoria(nombre);
        return ResponseEntity.status(200).body(c);
    }
}
