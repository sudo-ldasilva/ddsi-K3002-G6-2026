package com.ddsi.incentivos.controllers;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.incentivos.dto.DonanteDTO;
import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class DonanteController {

    @Autowired
    private GestorIncentivos gestorIncentivos;

    @GetMapping("/rankingDonantes")
    public ResponseEntity<ArrayList<DonanteDTO>> getRanking() {
        return ResponseEntity.status(200).body(gestorIncentivos.rankingMensual());
    }

    @GetMapping("/donantes/{mail}/insignias")
    public ResponseEntity<ArrayList<Insignia>> getInsignias(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorIncentivos.getInsigniasDonante(mail));
    }

    @GetMapping("/donantes/{mail}/mision")
    public ResponseEntity<Mision> getMision(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorIncentivos.getMision(mail));
    }

    @GetMapping("/donantes/{mail}/metricas")
    public ResponseEntity<Integer> getMetricas(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorIncentivos.getMetrica(mail));
    }
}
