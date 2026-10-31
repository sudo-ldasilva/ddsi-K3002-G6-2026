package com.ddsi.logistica.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.service.*;

@RestController
// TODO En el servicio de direcciones hay que enviar a logística
@RequestMapping("/direcciones")
public class DireccionController {

    @Autowired
    private GestorDireccion gestorDireccion;

    @PostMapping
    public ResponseEntity<Direccion> postDireccion(@RequestBody Direccion direccion) {
        return ResponseEntity.status(201).body(gestorDireccion.agregarDireccion(direccion));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Direccion> deleteDirecciones(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorDireccion.eliminarDireccion(uuid));
    }
}
