package com.ddsi.logistica.controllers;

import java.util.ArrayList;
import java.util.UUID;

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
import com.ddsi.logistica.service.GestorRuta;


@RestController
@RequestMapping("/rutas")
public class RutasController {

    @Autowired
    private GestorRuta gestorRuta;

    @PostMapping
    public ResponseEntity<ArrayList<Ruta>> generarRutas(@RequestBody ArrayList<DonacionIndependiente> donaciones) {
        try {
            ArrayList<Ruta> rutas = gestorRuta.crearRutas(donaciones);
            return ResponseEntity.status(201).body(rutas);
        } catch (Exception e) {
            return ResponseEntity.status(424).body(null); // No hay camiones que puedan llevar las donaciones
        }
    }

    @GetMapping("/{uuid}/mapa")
    public ResponseEntity<String> getMapa(@PathVariable UUID uuid) {
        Ruta ruta = gestorRuta.buscarRuta(uuid);
        if (ruta == null) return ResponseEntity.status(404).body(null);

        return ResponseEntity.status(200).body(ruta.crearMapa(new ArmadoDeMapaGoogleMaps()));
    }

}
