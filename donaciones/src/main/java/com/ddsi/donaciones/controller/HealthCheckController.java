package com.ddsi.donaciones.controller;

import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
public class HealthCheckController {

    @GetMapping
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Health Check OK!");
    }

    // Test
    @GetMapping("/kill")
    public ResponseEntity<String> exception() throws Exception {
        System.exit(5);
        return ResponseEntity.ok("Finalizando");
    }
}
