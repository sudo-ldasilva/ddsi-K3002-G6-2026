package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.dto.CanjeIngresoDTO;
import com.ddsi.autenticacion.security.AlmacenCodigosIngreso;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** El frontend cambia el código recibido en /auth/callback por la sesión (token + rol) y la cookie de renovación. Un solo uso, 60 s. */
@RestController
public class CanjeSesionController {

    private final AlmacenCodigosIngreso almacen;

    public CanjeSesionController(AlmacenCodigosIngreso almacen) {
        this.almacen = almacen;
    }

    @GetMapping("/sesion/canje")
    public CanjeIngresoDTO canjear(@RequestParam String codigo, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return almacen.canjear(codigo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código inválido o vencido."));
    }
}
