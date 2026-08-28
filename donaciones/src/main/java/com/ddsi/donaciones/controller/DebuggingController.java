package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.service.GestorDonaciones;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class DebuggingController {

    @PostMapping("/donaciones/segmentar")
    public ResponseEntity<ArrayList<DonacionIndependienteDTO>> segmentate() {
        try {
            ArrayList<DonacionIndependiente> dis = GestorDonaciones.getInstance().segmentarDonaciones();
            return ResponseEntity.status(200).body(
                    dis.stream()
                            .map(d -> d.toDto())
                            .collect(Collectors.toCollection(ArrayList::new))
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

    }

}
