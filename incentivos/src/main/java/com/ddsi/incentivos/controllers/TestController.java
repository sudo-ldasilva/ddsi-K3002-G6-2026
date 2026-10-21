package com.ddsi.incentivos.controllers;

import com.ddsi.incentivos.dto.DonacionesPorMailDTO;
import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @Autowired
    private GestorIncentivos gestorIncentivos;

    @PutMapping("/actualizarProgreso")
    public ResponseEntity<Void> actualizarProgreso(@RequestBody DonacionesPorMailDTO dto) {
        gestorIncentivos.actualizarProgreso(dto);
        return ResponseEntity.status(200).build();
    }

}
