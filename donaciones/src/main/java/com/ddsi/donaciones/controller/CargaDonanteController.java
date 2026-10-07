package com.ddsi.donaciones.controller;

import java.io.File;
import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ddsi.donaciones.service.CargaDeDatos;
import com.ddsi.donaciones.service.ResultadoCarga;

@RestController
@RequestMapping("/donantes")
public class CargaDonanteController {

    private final CargaDeDatos cargaDeDatos;

    public CargaDonanteController(CargaDeDatos cargaDeDatos) {
        this.cargaDeDatos = cargaDeDatos;
    }

    /**
     * POST /donantes/cargaCsv                    -> guarda en la base
     * POST /donantes/cargaCsv?soloValidar=true   -> sólo informa qué pasaría, sin guardar
     */
    @PostMapping("/cargaCsv")
    public ResponseEntity<?> cargarDesdeCSV(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(name = "soloValidar", defaultValue = "false") boolean soloValidar) throws IOException {

        if (archivo.isEmpty()) {
            return ResponseEntity.badRequest().body("El archivo está vacío.");
        }

        File temporal = File.createTempFile("donantes_", ".csv");

        try {
            archivo.transferTo(temporal);
            String ruta = temporal.getAbsolutePath();

            ResultadoCarga resultado = soloValidar
                    ? cargaDeDatos.validarDatos(ruta)
                    : cargaDeDatos.cargarDonantes(ruta);

            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error al procesar el CSV: " + e.getMessage());
        } finally {
            temporal.delete();
        }
    }
}
