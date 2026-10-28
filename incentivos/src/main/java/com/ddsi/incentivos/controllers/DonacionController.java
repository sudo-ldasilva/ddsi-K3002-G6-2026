package com.ddsi.incentivos.controllers;

import com.ddsi.incentivos.dto.DonacionesPorUUIDDTO;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController("/donaciones")
public class DonacionController {

    @Autowired
    private GestorIncentivos gestorIncentivos;

    @PostMapping
    public ResponseEntity<Void> actualizarProgreso(@RequestBody DonacionesPorUUIDDTO dto) {
        gestorIncentivos.actualizarProgreso(dto);
        return ResponseEntity.status(200).build();
    }
}
