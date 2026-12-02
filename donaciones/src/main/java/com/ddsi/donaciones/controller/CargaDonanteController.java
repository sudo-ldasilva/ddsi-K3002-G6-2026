package com.ddsi.donaciones.controller;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ddsi.donaciones.service.CargaDeDatos;
import com.ddsi.donaciones.service.ProgresoCarga;
import com.ddsi.donaciones.service.ProgresoImportacion;
import com.ddsi.donaciones.service.ResultadoCarga;

@RestController
@RequestMapping("/donantes")
public class CargaDonanteController {

    private final CargaDeDatos cargaDeDatos;
    private final ProgresoImportacion progreso;

    public CargaDonanteController(CargaDeDatos cargaDeDatos, ProgresoImportacion progreso) {
        this.cargaDeDatos = cargaDeDatos;
        this.progreso = progreso;
    }

    /**
     * POST /donantes/cargaCsv                    -> guarda en la base
     * POST /donantes/cargaCsv?soloValidar=true   -> sólo informa qué pasaría, sin guardar
     * Con importId, el avance queda consultable en GET /donantes/cargaCsv/progreso/{importId}.
     */
    @PostMapping("/cargaCsv")
    public ResponseEntity<?> cargarDesdeCSV(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(name = "soloValidar", defaultValue = "false") boolean soloValidar,
            @RequestParam(name = "importId", required = false) UUID importId) throws IOException {

        if (archivo.isEmpty()) {
            return ResponseEntity.badRequest().body("El archivo está vacío.");
        }

        File temporal = File.createTempFile("donantes_", ".csv");
        ProgresoCarga aviso = importId == null
                ? null
                : (procesadas, total) -> progreso.actualizar(importId, procesadas, total);

        try {
            archivo.transferTo(temporal);
            String ruta = temporal.getAbsolutePath();
            if (importId != null) progreso.iniciar(importId, 0);

            ResultadoCarga resultado = soloValidar
                    ? cargaDeDatos.validarDatos(ruta, aviso)
                    : cargaDeDatos.cargarDonantes(ruta, aviso);

            if (importId != null) progreso.finalizar(importId);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            if (importId != null) progreso.fallar(importId);
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error al procesar el CSV: " + e.getMessage());
        } finally {
            temporal.delete();
        }
    }

    /** GET /donantes/cargaCsv/progreso/{importId}: avance real de una importación en curso. */
    @GetMapping("/cargaCsv/progreso/{importId}")
    public ResponseEntity<ProgresoImportacion.Avance> progreso(@PathVariable UUID importId) {
        return ResponseEntity.ok(progreso.consultar(importId));
    }
}
