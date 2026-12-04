package com.ddsi.frontend.controller;

import com.ddsi.frontend.service.UbicacionesService;
import com.ddsi.frontend.service.UbicacionesService.Ubicacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.function.Supplier;

/**
 * Selects dependientes País → Provincia → Ciudad de los formularios del frontend.
 * Reenvía GET /paises/{id}/provincias y /provincias/{id}/ciudades del servicio de donaciones,
 * así los ids que elige el usuario son los del servicio. Si no responde: 503 (el formulario avisa).
 */
@RestController
public class UbicacionesController {

    private static final Logger log = LoggerFactory.getLogger(UbicacionesController.class);

    private final UbicacionesService ubicaciones;

    public UbicacionesController(UbicacionesService ubicaciones) {
        this.ubicaciones = ubicaciones;
    }

    @GetMapping("/ubicaciones/paises/{id}/provincias")
    public ResponseEntity<List<Ubicacion>> provincias(@PathVariable Integer id) {
        return responder(() -> ubicaciones.provincias(id));
    }

    @GetMapping("/ubicaciones/provincias/{id}/ciudades")
    public ResponseEntity<List<Ubicacion>> ciudades(@PathVariable Long id) {
        return responder(() -> ubicaciones.ciudades(id));
    }

    private static ResponseEntity<List<Ubicacion>> responder(Supplier<List<Ubicacion>> consulta) {
        try {
            return ResponseEntity.ok(consulta.get());
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar las ubicaciones: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(List.of());
        }
    }
}
