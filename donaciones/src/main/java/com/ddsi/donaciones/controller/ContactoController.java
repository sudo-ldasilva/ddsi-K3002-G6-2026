package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.ContactoRequestDTO;
import com.ddsi.donaciones.dto.ContactoResponseDTO;
import com.ddsi.donaciones.service.GestorDonantes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/contactos")
public class ContactoController {

    private final GestorDonantes gestorDonantes;

    public ContactoController(GestorDonantes gestorDonantes) {
        this.gestorDonantes = gestorDonantes;
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactoResponseDTO> actualizarContacto(@PathVariable Long id, @RequestBody ContactoRequestDTO contacto) {
        return ResponseEntity.status(200).body(gestorDonantes.actualizarContacto(id, contacto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ContactoResponseDTO> eliminarContacto(@PathVariable Long id) {
        return ResponseEntity.status(200).body(gestorDonantes.eliminarContacto(id));
    }
}
