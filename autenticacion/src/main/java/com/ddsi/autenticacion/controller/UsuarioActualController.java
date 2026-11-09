package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.dto.UsuarioResponseDTO;
import com.ddsi.autenticacion.errors.UsuarioNotFoundException;
import com.ddsi.autenticacion.service.GestorUsuarios;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Datos del usuario dueño del token (sirve para probar que el token viaja bien desde el frontend). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioActualController {

    private final GestorUsuarios gestorUsuarios;

    public UsuarioActualController(GestorUsuarios gestorUsuarios) {
        this.gestorUsuarios = gestorUsuarios;
    }

    @GetMapping("/yo")
    public UsuarioResponseDTO yo(@AuthenticationPrincipal Jwt jwt) {
        UUID id;
        try {
            id = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new UsuarioNotFoundException(); // token de servicio (client_credentials), no de usuario
        }
        return UsuarioResponseDTO.desde(gestorUsuarios.buscar(id));
    }
}
