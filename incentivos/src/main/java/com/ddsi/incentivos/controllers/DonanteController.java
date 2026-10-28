package com.ddsi.incentivos.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.incentivos.dto.DonacionesPorUUIDDTO;
import com.ddsi.incentivos.dto.DonanteDTO;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class DonanteController {

    @Autowired
    private GestorIncentivos gestorIncentivos;

    @GetMapping("/rankingDonantes")
    public ResponseEntity<ArrayList<DonanteDTO>> getRanking() {
        return ResponseEntity.status(200).body(gestorIncentivos.rankingMensual());
    }

    @GetMapping("/donantes/{uuid}/insignias")
    public ResponseEntity<List<Insignia>> getInsignias(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getInsigniasDonante(uuid));
    }

    @GetMapping("/donantes/{uuid}/mision")
    public ResponseEntity<Mision> getMision(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getMision(uuid));
    }

    @GetMapping("/donantes/{uuid}/metricas")
    public ResponseEntity<Integer> getMetricas(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getDonante(uuid).getProgresoActual());
    }

    @PostMapping("/donaciones")
    public ResponseEntity<Void> agregarDonaciones(@RequestBody DonacionesPorUUIDDTO dto) {
        gestorIncentivos.actualizarProgreso(dto);
        return ResponseEntity.status(200).build();
    }

    @PatchMapping("/donaciones/entregada/{uuid}")
    public ResponseEntity<Void> marcarEntregada(@PathVariable UUID uuid) {
        gestorIncentivos.marcarEntregada(uuid);
        return ResponseEntity.status(200).build();
    }

}
