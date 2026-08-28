package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonacionesPorMailDTO;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorDonantes;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import com.ddsi.donaciones.dto.BienDonadoDTO;
import com.ddsi.donaciones.dto.DonacionDTO;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

    @GetMapping
    public ResponseEntity<ArrayList<DonacionDTO>> getDonantes() {
        return ResponseEntity.status(200).body(
            GestorDonaciones.getInstance()
                            .getDonaciones()
                            .stream()
                            .map( d -> d.toDto() )
                            .collect(Collectors.toCollection(ArrayList::new))
        );
    }

    @PostMapping
    public ResponseEntity<DonacionDTO> donar(@RequestBody DonacionDTO dto) {
        try {
            Donacion donacion = new Donacion(dto);
            GestorDonaciones.getInstance().donar(donacion);
            return ResponseEntity.status(201).body(donacion.toDto());
        } catch (Exception e) {
            return ResponseEntity.status(404).body(null);
        }
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<Donacion> actualizarDonacion(@PathVariable UUID uuid, @RequestBody DonacionDTO dto) {
        Donacion donacion = GestorDonaciones.getInstance().getDonacionByUUID(uuid);
        if (donacion == null) return ResponseEntity.status(404).body(null);

        ArrayList<BienDonado> bienesListitos = new ArrayList<>();
        for (BienDonadoDTO bien : dto.getBienes()) {
            try {
                bienesListitos.add(new BienDonado(bien));
            } catch (Exception e) {
                return ResponseEntity.status(400).body(null);
            }
        }

        donacion.setBienes(bienesListitos);
        donacion.setDeposito(dto.getDireccionDeposito());
        donacion.setDonante(GestorDonantes.getInstance().getDonante(dto.getDonante()));
        donacion.setDescripcion(dto.getDescripcion());
        donacion.setFueSegmentada(dto.yaFueSegmentada());
        return ResponseEntity.status(200).body(donacion);
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Donacion> eliminarDonacion(@PathVariable UUID uuid) {
        Donacion donacion = GestorDonaciones.getInstance().eliminarDonacionByUUID(uuid);
        return ResponseEntity.status( (donacion != null) ? 200 : 404).body(donacion);
    }

    @GetMapping("/independientes")
    public ResponseEntity<ArrayList<DonacionIndependienteDTO>> getDonacionIndependientes() {
        ArrayList<DonacionIndependiente> donacion = GestorDonaciones.getInstance().getDonacionesIndependientes();
        return ResponseEntity.status(200).body(donacion.stream().map(d -> d.toDto()).collect(Collectors.toCollection(ArrayList::new)));
    }

    @GetMapping("/independientesPorMail")
    public ResponseEntity<ArrayList<DonacionesPorMailDTO>> getDonacionIndependientesPorMail() {
        ArrayList<DonacionIndependienteDTO> donaciones = GestorDonaciones.getInstance()
                .getDonacionesIndependientes()
                .stream()
                .map(d -> d.toDto())
                .collect(Collectors.toCollection(ArrayList::new));

        Map<String, ArrayList<DonacionIndependienteDTO>> agrupadas = donaciones.stream()
                .collect(Collectors.groupingBy(
                        DonacionIndependienteDTO::getMailDonante,
                        Collectors.toCollection(ArrayList::new)
                ));

        ArrayList<DonacionesPorMailDTO> resultado = agrupadas.entrySet().stream()
                .map(entry -> new DonacionesPorMailDTO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toCollection(ArrayList::new));
        return ResponseEntity.status(200).body(resultado);
    }

    @GetMapping("/independientes/{uuid}")
    public ResponseEntity<DonacionIndependienteDTO> getDonacionIndependiente(@PathVariable UUID uuid) {
        DonacionIndependiente di = GestorDonaciones.getInstance().getDonacionIndependienteByUUID(uuid);
        if (di == null) return ResponseEntity.status(404).body(null);
        return ResponseEntity.status(200).body(di.toDto());
    }

    @PutMapping("/independientes/{uuid}/comprobante")
    public ResponseEntity<DonacionIndependienteDTO> reemplazarComprobanteDonacion(@PathVariable UUID uuid, @RequestBody ComprobanteRecepcion comprobante) {
        DonacionIndependiente donacion = GestorDonaciones.getInstance().getDonacionIndependienteByUUID(uuid);
        if (donacion == null) return ResponseEntity.status(404).body(null);
        donacion.setComprobante(comprobante);
        return ResponseEntity.status(200).body(donacion.toDto());
    }

    @PostMapping("/independientes/{uuidDonacion}/asignaciones/{uuidNecesidad}")
    public ResponseEntity<Void> asignarDonacion(@PathVariable UUID uuidDonacion, @PathVariable UUID uuidNecesidad) {
        try {
            GestorDonaciones.getInstance().asignarDonacionIndependiente(uuidDonacion, uuidNecesidad);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(404).body(null);
        }
    }
}
