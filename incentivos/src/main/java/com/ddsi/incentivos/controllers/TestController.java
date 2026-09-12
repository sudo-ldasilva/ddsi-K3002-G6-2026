package com.ddsi.incentivos.controllers;

import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.services.GestorIncentivos;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @PostMapping("/actualizarProgreso")
    public ResponseEntity<Void> actualizarProgreso() throws DonanteNotFoundException {
        GestorIncentivos.getInstance().actualizarProgreso();
        return ResponseEntity.status(200).build();
    }

}
