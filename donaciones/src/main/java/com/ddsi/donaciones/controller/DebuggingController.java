package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.service.GestorDonaciones;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class DebuggingController {

    @Autowired
    private GestorDonaciones gestorDonaciones;

    @PostMapping("/donaciones/segmentar")
    public ResponseEntity<ArrayList<DonacionIndependienteDTO>> segmentate() {
        try {
            return ResponseEntity.status(200).body(gestorDonaciones.segmentarDonaciones());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

    }

}
