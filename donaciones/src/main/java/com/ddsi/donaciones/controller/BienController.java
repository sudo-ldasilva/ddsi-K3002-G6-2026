package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.BienRequestDTO;
import com.ddsi.donaciones.dto.BienResponseDTO;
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
    public ResponseEntity<List<BienResponseDTO>> getBienes() {
        return ResponseEntity.status(200).body(gestorBienes.getBienesDTO());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BienResponseDTO> getBien(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorBienes.getBienDTO(id));
    }

    @GetMapping(params = "subcategoriaId")
    public ResponseEntity<List<BienResponseDTO>> getBienesSubcategoria(@RequestParam Long subcategoriaId) {
        return ResponseEntity.status(200).body(gestorBienes.getBienesSubcategoria(subcategoriaId));
    }

    @PostMapping
    public ResponseEntity<BienResponseDTO> crearBien(@RequestBody BienRequestDTO bienDTO) {
        return ResponseEntity.status(201).body(gestorBienes.agregarBien(bienDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BienResponseDTO> actualizarBien(@PathVariable Long id, @RequestBody BienRequestDTO bienDTO) {
        return ResponseEntity.status(200).body(gestorBienes.modificarBien(id,  bienDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BienResponseDTO> eliminarBien(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorBienes.eliminarBien(id));
    }

    @GetMapping("/en_deposito")
    public ResponseEntity<List<BienResponseDTO>> getBienesEnDeposito() {
        return ResponseEntity.status(200).body(gestorBienes.getBienesEnDepositoDTO());
    }
}
