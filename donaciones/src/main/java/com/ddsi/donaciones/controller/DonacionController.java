package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonacionesPorMailDTO;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.GestorDonaciones;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import com.ddsi.donaciones.dto.DonacionDTO;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

    private GestorDonaciones gestorDonaciones;
    private Mapper mapper;

    public DonacionController(GestorDonaciones gestorDonaciones, Mapper mapper) {
        this.gestorDonaciones = gestorDonaciones;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ArrayList<DonacionDTO>> getDonantes() {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonaciones());
    }

    @PostMapping
    public ResponseEntity<DonacionDTO> donar(@RequestBody DonacionDTO dto) {
        gestorDonaciones.donar(dto);
        return ResponseEntity.status(201).body(dto);
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<DonacionDTO> actualizarDonacion(@PathVariable UUID uuid, @RequestBody DonacionDTO dto) {
        return ResponseEntity.status(200).body(gestorDonaciones.actualizarDonacion(uuid, dto));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<DonacionDTO> eliminarDonacion(@PathVariable UUID uuid) {
        DonacionDTO donacion = gestorDonaciones.eliminarDonacionByUUID(uuid);
        return ResponseEntity.status(200).body(donacion);
    }

    @GetMapping("/independientes")
    public ResponseEntity<ArrayList<DonacionIndependienteDTO>> getDonacionIndependientes() {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonacionesIndependientes());
    }

    @GetMapping("/independientesPorMail")
    public ResponseEntity<ArrayList<DonacionesPorMailDTO>> getDonacionIndependientesPorMail() {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonacionesIndependientesPorMail());
    }

    @GetMapping("/independientes/{uuid}")
    public ResponseEntity<DonacionIndependienteDTO> getDonacionIndependiente(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonacionIndependienteByUUID(uuid));
    }

    @PutMapping("/independientes/{uuid}/comprobante")
    public ResponseEntity<DonacionIndependienteDTO> reemplazarComprobanteDonacion(@PathVariable UUID uuid, @RequestBody ComprobanteRecepcion comprobante) {
        return ResponseEntity.status(200).body(gestorDonaciones.reemplazarComprobanteDonacion(uuid, comprobante));
    }

    @PostMapping("/independientes/{uuidDonacion}/asignaciones/{uuidNecesidad}")
    public ResponseEntity<Void> asignarDonacion(@PathVariable UUID uuidDonacion, @PathVariable UUID uuidNecesidad) {
        gestorDonaciones.asignarDonacionIndependiente(uuidDonacion, uuidNecesidad);
        return ResponseEntity.noContent().build();
    }
}
