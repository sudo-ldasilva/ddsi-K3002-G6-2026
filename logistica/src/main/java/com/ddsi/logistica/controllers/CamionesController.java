package com.ddsi.logistica.controllers;

import java.util.ArrayList;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.service.*;

@RestController
@RequestMapping("/camiones")
public class CamionesController {

    @GetMapping
    public ResponseEntity<ArrayList<Camion>> getCamiones() {
        return ResponseEntity.status(200).body(GestorRuta.getInstance().getCamiones());
    }

    @PostMapping
    public ResponseEntity<Camion> postCamiones(@RequestBody Camion camion) {
        GestorRuta.getInstance().agregarCamion(camion);
        return ResponseEntity.status(201).body(camion);
    }

    @GetMapping("/{patente}")
    public ResponseEntity<Camion> getCamiones(@PathVariable String patente) {
        Camion camion = GestorRuta.getInstance().buscarCamion(patente);
        return ResponseEntity.status( (camion == null) ? 200 : 404).body(camion);
    }

    @DeleteMapping("/{patente}")
    public ResponseEntity<Camion> deleteCamiones(@PathVariable String patente) {
        Camion camion = GestorRuta.getInstance().eliminarCamion(patente);
        return ResponseEntity.status( (camion == null) ? 200 : 404).body(camion);
    }

    @PutMapping("/{patente}")
    public ResponseEntity<Camion> putCamiones(@PathVariable String patente, @RequestBody Camion camionNuevo) {
        Camion camion = GestorRuta.getInstance().buscarCamion(patente);
        if (camion == null) return ResponseEntity.status(404).body(null);

        camion.setCapacidadVolumen(camionNuevo.getCapacidadVolumen());
        camion.setCapacidadCarga(camionNuevo.getCapacidadCarga());
        camion.setAltura(camionNuevo.getAltura());
        camion.setDisponible(camionNuevo.getDisponible());

        return ResponseEntity.status(200).body(camion);
    }
}
