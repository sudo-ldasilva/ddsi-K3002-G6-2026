package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.mapper.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.dto.RankingDTO;
import com.ddsi.donaciones.service.AlgoritmoPrioridadSubatendidos;
import com.ddsi.donaciones.service.Rankeador;
import com.ddsi.donaciones.service.AlgoritmoSeleccion;

@RestController
@RequestMapping("/rankingNecesidades")
public class RankingController {

    private final Mapper mapper;
    private final Rankeador rankeador;

    public RankingController(Mapper mapper, Rankeador rankeador) {
        this.mapper = mapper;
        this.rankeador = rankeador;
    }

    @GetMapping("/{uuidDonacionIndependiente}")
    public ResponseEntity<List<RankingDTO>> getRanking(@PathVariable UUID uuidDonacionIndependiente) {
        return ResponseEntity.status(200).body(rankeador.generarRankings(uuidDonacionIndependiente).stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new)));
    }
}
