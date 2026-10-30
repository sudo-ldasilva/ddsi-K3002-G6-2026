package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.dto.DonacionResponseDTO;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.GestorDonaciones;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class DebuggingController {

    private GestorDonaciones gestorDonaciones;
    private Mapper mapper;

    @Autowired
    public DebuggingController(GestorDonaciones gestorDonaciones, Mapper mapper) {
        this.gestorDonaciones = gestorDonaciones;
        this.mapper = mapper;
    }

    @PostMapping("/donaciones/segmentar")
    public ResponseEntity<List<DonacionIndependienteDTO>> segmentate() {
        List<DonacionIndependiente> donacionesSegmentadas = gestorDonaciones.segmentarDonaciones();
        List<DonacionIndependienteDTO> donacionesSegmentadasDTO = new ArrayList<>();
        if (!donacionesSegmentadas.isEmpty()) {
            donacionesSegmentadasDTO = donacionesSegmentadas.stream()
                                                            .map(mapper::toDTO)
                                                            .collect(Collectors.toCollection(ArrayList::new));
        }
        return ResponseEntity.status(200).body(donacionesSegmentadasDTO);
    }

}
