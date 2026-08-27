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

import com.ddsi.logistica.domain.*;
import com.ddsi.logistica.service.*;

@RestController
@RequestMapping("/rutas")
public class RutasController {

    @PostMapping
    public ResponseEntity<ArrayList<Ruta>> generarRutas(@RequestBody ArrayList<DonacionIndependiente> donaciones) {
        try {
            ArrayList<Ruta> rutas = GestorRuta.getInstance().crearRutas(donaciones);
            return ResponseEntity.status(201).body(rutas);
        } catch (Exception e) {
            e.printStackTrace(); // TODO Borrar
            return ResponseEntity.status(424).body(null); // No hay camiones que puedan llevar las donaciones
        }
    }

}
