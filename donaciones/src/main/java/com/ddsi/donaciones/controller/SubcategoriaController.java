package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.SubcategoriaResponseDTO;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
import com.ddsi.donaciones.service.GestorSubcategorias;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subcategorias")
public class SubcategoriaController {

    private GestorSubcategorias gestorSubcategorias;

    public SubcategoriaController(GestorSubcategorias gestorSubcategorias) {
        this.gestorSubcategorias = gestorSubcategorias;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SubcategoriaResponseDTO> borrarSubcategoria(@PathVariable Long id){
        return ResponseEntity.status(200).body(gestorSubcategorias.eliminarSubcategoria(id));
    }
}
