package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.dto.DireccionDTO;
import com.ddsi.donaciones.service.GestorDirecciones;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class DireccionController {

    private final GestorDirecciones gestorDirecciones;

    @Autowired
    public DireccionController(GestorDirecciones gestorDirecciones) {
        this.gestorDirecciones = gestorDirecciones;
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

    @PostMapping("/direcciones")
    public ResponseEntity<DireccionDTO> registrarDireccion(@RequestBody DireccionDTO direccionDTO) {
        return ResponseEntity.status(200).body(gestorDirecciones.registrarDireccion(direccionDTO));
    }

    @GetMapping("/direcciones/{uuid}")
    public ResponseEntity<DireccionDTO> obtenerDireccion(@PathVariable String uuid) {
        return ResponseEntity.status(200).body(gestorDirecciones.obtenerDireccion(UUID.fromString(uuid)));
    }
}
