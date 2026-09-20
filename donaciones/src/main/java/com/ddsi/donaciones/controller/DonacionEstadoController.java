package com.ddsi.donaciones.controller;

import java.time.LocalDate;
import java.util.UUID;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;

import org.springframework.beans.factory.annotation.Autowired;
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
    private final Mapper mapper;

    public DonacionEstadoController(GestorDonaciones gestorDonaciones, Mapper mapper) {
        this.gestorDonaciones = gestorDonaciones;
        this.mapper = mapper;
    }

    @PutMapping
    public ResponseEntity<DonacionIndependienteDTO> actualizarEstadoDonacionIndependiente(@PathVariable UUID uuid, @RequestBody EstadoDeDonacion estado) {
        DonacionIndependiente donacion = mapper.toEntity(gestorDonaciones.getDonacionIndependienteByUUID(uuid));
        donacion.cambiarEstado(new EstadoDonacion(estado, LocalDate.now()));
        return ResponseEntity.status(200).body(mapper.toDTO(donacion));
    }
}
