package com.ddsi.donaciones.controller;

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
import com.ddsi.donaciones.service.AlgoritmoPrioridadSubatendidos;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.Rankeador;
import com.ddsi.donaciones.service.AlgoritmoSeleccion;

@RestController
@RequestMapping("/rankingNecesidades")
public class RankingController {

    @GetMapping("/{uuidDonacionIndependiente}")
    public ResponseEntity<ArrayList<RankingDTO>> getRanking(@PathVariable UUID uuidDonacionIndependiente) {
        try {
            ArrayList<AlgoritmoSeleccion> algoritmos = new ArrayList<>();
            algoritmos.add(new AlgoritmoPrioridadSubatendidos());
            DonacionIndependiente dis = GestorDonaciones.getInstance().getDonacionIndependienteByUUID(uuidDonacionIndependiente);
            if (dis == null) return ResponseEntity.status(404).body(null);
            return ResponseEntity.status(200).body(new Rankeador(algoritmos).generarRankings(dis).stream().map(r -> r.toDto()).collect(Collectors.toCollection(ArrayList::new)));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(null);
        }
    }

}
