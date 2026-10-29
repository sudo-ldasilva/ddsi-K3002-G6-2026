package com.ddsi.incentivos.controllers;

import com.ddsi.incentivos.dto.DonacionesPorUUIDDTO;
import com.ddsi.incentivos.services.GestorIncentivos;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

    private final GestorIncentivos gestorIncentivos;

    public DonacionController(GestorIncentivos gestorIncentivos) {
        this.gestorIncentivos = gestorIncentivos;
    }

    @PostMapping
    public ResponseEntity<Void> agregarDonaciones(@RequestBody DonacionesPorUUIDDTO dto) {
        gestorIncentivos.actualizarProgreso(dto);
        return ResponseEntity.status(200).build();
    }

    @PatchMapping("/entregada/{uuid}")
    public ResponseEntity<Void> marcarEntregada(@PathVariable UUID uuid) {
        gestorIncentivos.marcarEntregada(uuid);
        return ResponseEntity.status(200).build();
    }
}
