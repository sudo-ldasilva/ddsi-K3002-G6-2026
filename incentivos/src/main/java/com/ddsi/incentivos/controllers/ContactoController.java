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

    @Autowired
    private GestorIncentivos gestorIncentivos;

    // TODO: Si elimino un contacto, la BD se queja diciendo que todavía existe un
    // Donante con el contacto. Hay que solucionar eso. Pero Estoy cansado jefe. Lo
    // vemos después
    @DeleteMapping("/{id}")
    public ResponseEntity<Contacto> eliminarContacto(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorIncentivos.eliminarContacto(id));
    }
}
