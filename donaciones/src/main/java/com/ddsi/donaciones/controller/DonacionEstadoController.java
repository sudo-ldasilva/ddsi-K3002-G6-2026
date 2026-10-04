package com.ddsi.donaciones.controller;

import java.util.UUID;

import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/donaciones/independientes/{uuid}/estado")
public class DonacionEstadoController {

    private final GestorDonaciones gestorDonaciones;

    public DonacionEstadoController(GestorDonaciones gestorDonaciones) {
        this.gestorDonaciones = gestorDonaciones;
    }

    @PutMapping
    public ResponseEntity<DonacionIndependienteDTO> actualizarEstadoDonacionIndependiente(@PathVariable UUID uuid, @RequestBody EstadoDeDonacion estado) {
        return ResponseEntity.status(200).body(gestorDonaciones.cambiarEstado(uuid, estado));
    }
}
