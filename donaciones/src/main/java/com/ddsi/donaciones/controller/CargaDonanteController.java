package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.service.CargaDeDatosDesdeCSV;
import com.ddsi.donaciones.service.GestorDonantes;

@RestController
@RequestMapping("/donantes")
public class CargaDonanteController {

    private final Mapper mapper;
    private  final GestorDonantes gestorDonantes;

    public CargaDonanteController(Mapper mapper, GestorDonantes gestorDonantes) {
        this.mapper = mapper;
        this.gestorDonantes = gestorDonantes;
    }

    @PostMapping("/cargaCsv")
    public ResponseEntity<String> cargarDesdeCSV(@RequestParam("archivo") MultipartFile archivo) throws IOException {

        if (archivo.isEmpty()) {
            return ResponseEntity.badRequest().body("El archivo está vacío.");
        }

        File temporal = File.createTempFile("donantes_", ".csv");

        try {
            archivo.transferTo(temporal);

            ArrayList<Donante> donantesActuales = gestorDonantes.getDonantes().stream().map(d -> mapper.toEntity(d)).collect(Collectors.toCollection(ArrayList::new));

            CargaDeDatosDesdeCSV carga = new CargaDeDatosDesdeCSV();

            ArrayList<Donante> ds = carga.cargarDonantes(donantesActuales, temporal.getAbsolutePath());
            //gestorDonantes.setDonantes(ds); TODO ver como actualizar y cargar los donantes del csv (no puedo diferenciar entre nuevos y cargados)

            return ResponseEntity.ok(
                    String.format("Carga completada. Donantes totales: %d.", ds.size()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error al procesar el CSV: " + e.getMessage());
        } finally {
            temporal.delete();
        }
    }
}
