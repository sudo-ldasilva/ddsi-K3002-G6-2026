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

import com.ddsi.logistica.config.AccesoAdmin;
import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.service.*;

/**
 * Camiones. Las escrituras exigen rol ADMIN (ver SeguridadConfig) y el mail del chofer
 * solo se devuelve a un administrador.
 */
@RestController
@RequestMapping("/camiones")
public class CamionesController {

    @Autowired
    private GestorCamion gestorCamion;

    @Autowired
    private AccesoAdmin acceso;

    @GetMapping
    public ResponseEntity<List<CamionDTO>> getCamiones() {
        return ResponseEntity.status(200).body(gestorCamion.getCamiones().stream().map(this::visible).toList());
    }

    @PostMapping
    public ResponseEntity<CamionDTO> postCamiones(@RequestBody CamionDTO camion) {
        return ResponseEntity.status(201).body(visible(gestorCamion.agregarCamion(camion)));
    }

    @GetMapping("/{patente}")
    public ResponseEntity<CamionDTO> getCamiones(@PathVariable String patente) {
        return ResponseEntity.status(200).body(visible(gestorCamion.buscarCamion(patente)));
    }

    @DeleteMapping("/{patente}")
    public ResponseEntity<CamionDTO> deleteCamiones(@PathVariable String patente) {
        return ResponseEntity.status(200).body(visible(gestorCamion.eliminarCamion(patente)));
    }

    @PutMapping("/{patente}")
    public ResponseEntity<CamionDTO> putCamiones(@PathVariable String patente, @RequestBody CamionDTO camionNuevo) {
        return ResponseEntity.status(200).body(visible(gestorCamion.actualizarCamion(patente, camionNuevo)));
    }

    /** Asigna el chofer (su mail) al camión. Body: {"email": "..."}; email null deja el camión sin chofer. */
    @PutMapping("/{patente}/chofer")
    public ResponseEntity<CamionDTO> putChofer(@PathVariable String patente, @RequestBody ChoferCamionDTO chofer) {
        return ResponseEntity.status(200).body(visible(gestorCamion.asignarChofer(patente, chofer == null ? null : chofer.email())));
    }

    public record ChoferCamionDTO(String email) { }

    /** Quita el mail del chofer si quien consulta no es administrador. */
    private CamionDTO visible(CamionDTO camion) {
        if (camion != null) camion.setEmail(acceso.emailChoferVisible(camion.getEmail()));
        return camion;
    }
}
