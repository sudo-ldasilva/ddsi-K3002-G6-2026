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

    @Autowired
    private GestorCamion gestorCamion;

    // TODO Hacer CamionRequestDTO y CamionResponseDTO porque sino podría modificar
    // en el DTO de request el atributo de "activo" y esto no tendría efecto

    @GetMapping
    public ResponseEntity<ArrayList<Camion>> getCamiones() {
        return ResponseEntity.status(200).body(gestorCamion.getCamiones());
    }

    @PostMapping
    public ResponseEntity<Camion> postCamiones(@RequestBody Camion camion) {
        gestorCamion.agregarCamion(camion);
        return ResponseEntity.status(201).body(camion);
    }

    @GetMapping("/{patente}")
    public ResponseEntity<Camion> getCamiones(@PathVariable String patente) {
        Camion camion = gestorCamion.buscarCamion(patente);
        return ResponseEntity.status(200).body(camion);
    }

    @DeleteMapping("/{patente}")
    public ResponseEntity<Camion> deleteCamiones(@PathVariable String patente) {
        Camion camion = gestorCamion.eliminarCamion(patente);
        return ResponseEntity.status(200).body(camion);
    }

    @PutMapping("/{patente}")
    public ResponseEntity<Camion> putCamiones(@PathVariable String patente, @RequestBody Camion camionNuevo) {
        Camion camion = gestorCamion.actualizarCamion(patente, camionNuevo);
        return ResponseEntity.status(200).body(camion);
    }
}
