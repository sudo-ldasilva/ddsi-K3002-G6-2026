package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.service.GestorDonaciones;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/")
public class DebuggingController {

    private GestorDonaciones gestorDonaciones;

    @Autowired
    public DebuggingController(GestorDonaciones gestorDonaciones) {
        this.gestorDonaciones = gestorDonaciones;
    }

    @PostMapping("/donaciones/segmentar")
    public ResponseEntity<List<DonacionIndependienteDTO>> segmentate() {
        try {
            return ResponseEntity.status(200).body(gestorDonaciones.segmentarDonaciones());
        } catch (Exception _) {
            return ResponseEntity.badRequest().build();
        }

    }

}
