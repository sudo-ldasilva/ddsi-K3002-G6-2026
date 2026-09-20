package com.ddsi.donaciones.controller;

import com.ddsi.donaciones.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.dto.RankingDTO;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.service.AlgoritmoPrioridadSubatendidos;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.Rankeador;
import com.ddsi.donaciones.service.AlgoritmoSeleccion;

@RestController
@RequestMapping("/rankingNecesidades")
public class RankingController {

    @Autowired
    private GestorDonaciones gestorDonaciones;
    @Autowired
    private Mapper mapper;

    @GetMapping("/{uuidDonacionIndependiente}")
    public ResponseEntity<ArrayList<RankingDTO>> getRanking(@PathVariable UUID uuidDonacionIndependiente) {
        ArrayList<AlgoritmoSeleccion> algoritmos = new ArrayList<>();
        algoritmos.add(new AlgoritmoPrioridadSubatendidos());
        DonacionIndependiente dis = mapper.toEntity(gestorDonaciones.getDonacionIndependienteByUUID(uuidDonacionIndependiente));
        return ResponseEntity.status(200).body(new Rankeador(algoritmos).generarRankings(dis).stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new)));
    }

}
