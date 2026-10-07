package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.BienDTO;
import com.ddsi.donaciones.service.GestorBienes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bienes")
public class BienController {

    private final GestorBienes gestorBienes;

    @Autowired
    public BienController(GestorBienes gestorBienes) {
        this.gestorBienes = gestorBienes;
    }

    @GetMapping
    public ResponseEntity<List<BienDTO>> getBienes() {
        return ResponseEntity.status(200).body(gestorBienes.getBienesDTO());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BienDTO> getBien(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorBienes.getBienDTO(id));
    }

    @GetMapping(params = "subcategoriaId")
    public ResponseEntity<List<BienDTO>> getBienesSubcategoria(@RequestParam Long subcategoriaId) {
        return ResponseEntity.status(200).body(gestorBienes.getBienesSubcategoria(subcategoriaId));
    }

    @PostMapping
    public ResponseEntity<BienDTO> crearBien(@RequestBody BienDTO bienDTO) {
        return ResponseEntity.status(201).body(gestorBienes.agregarBien(bienDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BienDTO> actualizarBien(@PathVariable Long id, @RequestBody BienDTO bienDTO) {
        return ResponseEntity.status(200).body(gestorBienes.modificarBien(id,  bienDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BienDTO> eliminarBien(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorBienes.eliminarBien(id));
    }
}
