package com.ddsi.incentivos.controllers;

import java.util.List;
import java.util.UUID;

import com.ddsi.incentivos.dto.ContactoRequestDTO;
import com.ddsi.incentivos.dto.DonanteRequestDTO;
import com.ddsi.incentivos.dto.DonanteResponseDTO;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donantes")
public class DonanteController {

    private final GestorIncentivos gestorIncentivos;

    public DonanteController(GestorIncentivos gestorIncentivos) {
        this.gestorIncentivos = gestorIncentivos;
    }

    @PostMapping
    public ResponseEntity<DonanteResponseDTO> crearDonante(@RequestBody DonanteRequestDTO donante) {
        return ResponseEntity.status(200).body(gestorIncentivos.crearDonante(donante));
    }

    // TODO Testing
    @GetMapping
    public ResponseEntity<List<DonanteResponseDTO>> verDonantes() {
        return ResponseEntity.status(200).body(gestorIncentivos.getDonantes());
    }

    @GetMapping("/ranking")
    public ResponseEntity<List<DonanteResponseDTO>> getRanking() {
        return ResponseEntity.status(200).body(gestorIncentivos.rankingMensual());
    }

    @GetMapping("/{uuid}/insignias")
    public ResponseEntity<List<Insignia>> getInsignias(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getInsigniasDonante(uuid));
    }

    @GetMapping("/{uuid}/mision")
    public ResponseEntity<Mision> getMision(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getMision(uuid));
    }

    @GetMapping("/{uuid}/metricas")
    public ResponseEntity<Integer> getMetricas(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorIncentivos.getDonante(uuid).getProgresoActual());
    }

    @PostMapping("/{uuid}/contactos")
    public ResponseEntity<Contacto> agregarContacto(@PathVariable UUID uuid, @RequestBody ContactoRequestDTO contacto) {
        System.out.println("ENTRAAAAAAAAAAAAAAAA " + contacto.getDireccion() + "     -   " + contacto.getTipoContacto());
        return ResponseEntity.status(200).body(gestorIncentivos.agregarContacto(uuid, contacto));
    }
}
