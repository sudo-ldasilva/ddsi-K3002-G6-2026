package com.ddsi.incentivos.controllers;

import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/contactos")
public class ContactoController {

    private final GestorIncentivos gestorIncentivos;

    public ContactoController(GestorIncentivos gestorIncentivos) {
        this.gestorIncentivos = gestorIncentivos;
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Contacto> eliminarContacto(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorIncentivos.eliminarContacto(id));
    }
}
