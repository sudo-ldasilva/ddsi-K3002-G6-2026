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
        ArrayList<DonanteDTO> rankingDTO = gestorIncentivos.rankingMensual()
                                                           .stream()
                                                           .map(d -> new DonanteDTO(d))
                                                           .collect(Collectors.toCollection(ArrayList::new));

        return ResponseEntity.status(200).body(rankingDTO);
    }

    @GetMapping("/donantes/{mail}/insignias")
    public ResponseEntity<ArrayList<Insignia>> getInsignias(@PathVariable String mail) throws DonanteNotFoundException {
        Donante donante = gestorIncentivos.getDonante(mail);
        return ResponseEntity.status(200).body(donante.getInsignias());
    }

    @GetMapping("/donantes/{mail}/mision")
    public ResponseEntity<Mision> getMisiones(@PathVariable String mail) throws DonanteNotFoundException {
        Donante donante = gestorIncentivos.getDonante(mail);
        return ResponseEntity.status(200).body(donante.getMisionActual());
    }

    @GetMapping("/donantes/{mail}/metricas")
    public ResponseEntity<Integer> getMetricas(@PathVariable String mail) throws DonanteNotFoundException {
        Donante donante = gestorIncentivos.getDonante(mail);
        if (donante == null) return ResponseEntity.status(404).body(null);
        return ResponseEntity.status(200).body(donante.getMisionActual().getProgresoActual(donante));
    }
}
