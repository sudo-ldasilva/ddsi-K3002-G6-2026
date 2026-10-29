package com.ddsi.logistica.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Rutas.ArmadoDeMapaGoogleMaps;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.service.GestorRuta;

@RestController
@RequestMapping("/rutas")
public class RutasController {

    @Autowired
    private GestorRuta gestorRuta;

    @PostMapping
    public ResponseEntity<ArrayList<RutaDTO>> generarRutas(@RequestBody List<DonacionIndependienteDTO> donacionesDTO) {
        return ResponseEntity.status(201).body(gestorRuta.crearRutas(donacionesDTO));
    }

    @GetMapping("/{uuid}/mapa")
    public ResponseEntity<String> getMapa(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorRuta.getMapa(uuid));
    }

}
