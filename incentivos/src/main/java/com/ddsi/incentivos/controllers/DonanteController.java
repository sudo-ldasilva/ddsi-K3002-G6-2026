package com.ddsi.incentivos.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.incentivos.dto.DonacionesPorMailDTO;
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

    @GetMapping("/donantes/{mail}/insignias")
    public ResponseEntity<List<Insignia>> getInsignias(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorIncentivos.getInsigniasDonante(mail));
    }

    @GetMapping("/donantes/{mail}/mision")
    public ResponseEntity<Mision> getMision(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorIncentivos.getMision(mail));
    }

    @GetMapping("/donantes/{mail}/metricas")
    public ResponseEntity<Integer> getMetricas(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorIncentivos.getDonante(mail).getProgresoActual());
    }

    @PostMapping("/donaciones")
    public ResponseEntity<Void> agregarDonaciones(@RequestBody DonacionesPorMailDTO dto) {
        gestorIncentivos.actualizarProgreso(dto);
        return ResponseEntity.status(200).build();
    }

    @PatchMapping("/donaciones/entregada/{uuid}")
    public ResponseEntity<Void> marcarEntregada(@PathVariable UUID uuid) {
        gestorIncentivos.marcarEntregada(uuid);
        return ResponseEntity.status(200).build();
    }

}
