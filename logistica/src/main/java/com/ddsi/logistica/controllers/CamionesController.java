package com.ddsi.logistica.controllers;

import java.util.List;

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

import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.service.*;

@RestController
@RequestMapping("/camiones")
public class CamionesController {

    @Autowired
    private GestorCamion gestorCamion;

    @GetMapping
    public ResponseEntity<List<CamionDTO>> getCamiones() {
        return ResponseEntity.status(200).body(gestorCamion.getCamiones());
    }

    @PostMapping
    public ResponseEntity<CamionDTO> postCamiones(@RequestBody CamionDTO camion) {
        return ResponseEntity.status(201).body(gestorCamion.agregarCamion(camion));
    }

    @GetMapping("/{patente}")
    public ResponseEntity<CamionDTO> getCamiones(@PathVariable String patente) {
        return ResponseEntity.status(200).body(gestorCamion.buscarCamion(patente));
    }

    @DeleteMapping("/{patente}")
    public ResponseEntity<CamionDTO> deleteCamiones(@PathVariable String patente) {
        return ResponseEntity.status(200).body(gestorCamion.eliminarCamion(patente));
    }

    @PutMapping("/{patente}")
    public ResponseEntity<CamionDTO> putCamiones(@PathVariable String patente, @RequestBody CamionDTO camionNuevo) {
        return ResponseEntity.status(200).body(gestorCamion.actualizarCamion(patente, camionNuevo));
    }
}
