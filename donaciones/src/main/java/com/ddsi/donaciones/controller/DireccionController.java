package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.dto.DireccionResponseDTO;
import com.ddsi.donaciones.service.GestorDirecciones;
import com.ddsi.donaciones.service.GestorDonaciones;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class DireccionController {

    private final GestorDirecciones gestorDirecciones;
    private final GestorDonaciones gestorDonaciones;

    @Autowired
    public DireccionController(GestorDirecciones gestorDirecciones, GestorDonaciones gestorDonaciones) {
        this.gestorDirecciones = gestorDirecciones;
        this.gestorDonaciones = gestorDonaciones;
    }

    @GetMapping("/paises")
    public ResponseEntity<List<Pais>> recibirPaises(){
        return ResponseEntity.status(200).body(gestorDirecciones.getPaises());
    }

    @GetMapping("/paises/{id}/provincias")
    public ResponseEntity<List<Provincia>> recibirProvincias(@PathVariable int id){
        return ResponseEntity.status(200).body(gestorDirecciones.getProvinciasDePais(id));
    }

    @GetMapping("/provincias/{id}/ciudades")
    public ResponseEntity<List<Ciudad>> recibirCiudades(@PathVariable Long id){
        return ResponseEntity.status(200).body(gestorDirecciones.getCiudadesDeProvincia(id));
    }

    @GetMapping("/ciudades/{id}")
    public ResponseEntity<Ciudad> recibirCiudad(@PathVariable Long id){
        return ResponseEntity.status(200).body(gestorDirecciones.obtenerCiudad(id));
    }

    @GetMapping("/direcciones/{uuid}")
    public ResponseEntity<DireccionResponseDTO> obtenerDireccion(@PathVariable String uuid) {
        return ResponseEntity.status(200).body(gestorDirecciones.obtenerDireccion(UUID.fromString(uuid)));
    }

    @GetMapping("/direcciones/depositos")
    public ResponseEntity<List<DireccionResponseDTO>> obtenerDireccionesDeposito() {
        return ResponseEntity.status(200).body(gestorDonaciones.getDepositos());
    }
}
