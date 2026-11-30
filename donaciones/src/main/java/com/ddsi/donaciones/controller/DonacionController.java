package com.ddsi.donaciones.controller;

import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonacionRequestDTO;
import com.ddsi.donaciones.service.GestorDonaciones;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ddsi.donaciones.dto.DonacionResponseDTO;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

    private final GestorDonaciones gestorDonaciones;

    public DonacionController(GestorDonaciones gestorDonaciones) {
        this.gestorDonaciones = gestorDonaciones;
    }

    @GetMapping
    public ResponseEntity<List<DonacionResponseDTO>> getDonaciones() {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonaciones());
    }

    @PostMapping
    public ResponseEntity<DonacionResponseDTO> donar(@RequestBody DonacionRequestDTO dto) {
        return ResponseEntity.status(201).body(gestorDonaciones.donar(dto));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<DonacionResponseDTO> actualizarDonacion(@PathVariable UUID uuid, @RequestBody DonacionRequestDTO dto) {
        return ResponseEntity.status(200).body(gestorDonaciones.actualizarDonacion(uuid, dto));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<DonacionResponseDTO> eliminarDonacion(@PathVariable UUID uuid) {
        DonacionResponseDTO donacion = gestorDonaciones.eliminarDonacionByUUID(uuid);
        return ResponseEntity.status(200).body(donacion);
    }

    @GetMapping("/con_imagenes")
    public ResponseEntity<List<DonacionResponseDTO>> getDonacionesConImagenes() {
        return ResponseEntity.ok(gestorDonaciones.getDonacionesConImagenesUltimoMes());
    }

    @GetMapping("/independientes")
    public ResponseEntity<List<DonacionIndependienteDTO>> getDonacionIndependientes(@RequestParam boolean asignadas) {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonacionesIndependientes(asignadas));
    }

    @GetMapping("/independientes/en_deposito")
    public ResponseEntity<List<DonacionIndependienteDTO>> getDonacionIndependientesEnDeposito() {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonacionesIndependientesEnDeposito());
    }

    @GetMapping("/independientes/{uuid}")
    public ResponseEntity<DonacionIndependienteDTO> getDonacionIndependiente(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorDonaciones.getDonacionIndependienteByUUIDDTO(uuid));
    }

    @PutMapping("/independientes/{uuid}/comprobante")
    public ResponseEntity<DonacionIndependienteDTO> reemplazarComprobanteDonacion(@PathVariable UUID uuid, @RequestBody ComprobanteRecepcion comprobante) {
        return ResponseEntity.status(200).body(gestorDonaciones.reemplazarComprobanteDonacion(uuid, comprobante));
    }

    @PostMapping("/independientes/{uuid}/estado_vencido")
    public ResponseEntity<DonacionIndependienteDTO> marcarDonacionVencida(@PathVariable UUID uuid){
        return ResponseEntity.status(201).body(gestorDonaciones.cambiarEstadoVencida(uuid));
    }
}
