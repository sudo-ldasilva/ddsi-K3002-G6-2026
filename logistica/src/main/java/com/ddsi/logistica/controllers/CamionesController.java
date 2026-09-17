package com.ddsi.logistica.controllers;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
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

    //TODO ver si deberia ser gestor ruta o si deberiamos de hacer un gestor camiones
    @Autowired
    private GestorRuta gestorRuta;

    @GetMapping
    public ResponseEntity<ArrayList<Camion>> getCamiones() {
        return ResponseEntity.status(200).body(gestorRuta.getCamiones());
    }

    @PostMapping
    public ResponseEntity<Camion> postCamiones(@RequestBody Camion camion) {
        gestorRuta.agregarCamion(camion);
        return ResponseEntity.status(201).body(camion);
    }

    @GetMapping("/{patente}")
    public ResponseEntity<Camion> getCamiones(@PathVariable String patente) {
        Camion camion = gestorRuta.buscarCamion(patente);
        return ResponseEntity.status( (camion == null) ? 200 : 404).body(camion);
    }

    @DeleteMapping("/{patente}")
    public ResponseEntity<Camion> deleteCamiones(@PathVariable String patente) {
        Camion camion = gestorRuta.eliminarCamion(patente);
        return ResponseEntity.status( (camion == null) ? 200 : 404).body(camion);
    }

    @PutMapping("/{patente}")
    public ResponseEntity<Camion> putCamiones(@PathVariable String patente, @RequestBody Camion camionNuevo) {
        Camion camion = gestorRuta.buscarCamion(patente);
        if (camion == null) return ResponseEntity.status(404).body(null);

        camion.setCapacidadVolumen(camionNuevo.getCapacidadVolumen());
        camion.setCapacidadCarga(camionNuevo.getCapacidadCarga());
        camion.setAltura(camionNuevo.getAltura());
        camion.setDisponible(camionNuevo.getDisponible());

        return ResponseEntity.status(200).body(camion);
    }
}
