package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.broker.InstanciasLogistica;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/instanciasLogistica")
public class InstanciasLogisticaController {

    private final InstanciasLogistica instancias;

    public InstanciasLogisticaController(InstanciasLogistica instancias) {
        this.instancias = instancias;
    }

    public record InstanciaRequest(String nombre) { }

    public record InstanciaEstado(String nombre, boolean encendida) { }

    // Lista las instancias en orden de preferencia, diciendo cuáles están prendidas
    @GetMapping
    public List<InstanciaEstado> listar() {
        return instancias.todas().stream()
                .map(n -> new InstanciaEstado(n, instancias.estaEncendida(n)))
                .toList();
    }

    // Registra una instancia nueva (el nombre = logistica.instancia.id de esa instancia)
    @PostMapping
    public ResponseEntity<?> agregar(@RequestBody InstanciaRequest req) {
        if (req.nombre() == null || req.nombre().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El nombre es obligatorio"));
        }
        String nombre = req.nombre().trim();
        if (!instancias.agregar(nombre)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "La instancia '" + nombre + "' ya está registrada"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new InstanciaEstado(nombre, instancias.estaEncendida(nombre)));
    }

    @DeleteMapping("/{nombre}")
    public ResponseEntity<?> quitar(@PathVariable String nombre) {
        if (!instancias.quitar(nombre)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "La instancia '" + nombre + "' no está registrada"));
        }
        return ResponseEntity.noContent().build();
    }
}
