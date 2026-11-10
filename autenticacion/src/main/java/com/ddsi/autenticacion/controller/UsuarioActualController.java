package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.domain.RolesKeycloak;
import com.ddsi.autenticacion.dto.SesionResponseDTO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Datos del usuario dueño del token (sirve para probar que el token viaja bien desde el frontend). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioActualController {
    @GetMapping("/yo")
    public SesionResponseDTO yo(@AuthenticationPrincipal Jwt jwt) {
        Rol rol = RolesKeycloak.rolUnico(jwt.getClaims());
        return new SesionResponseDTO(null, "Bearer", jwt.getExpiresAt(), jwt.getSubject(),
                jwt.getClaimAsString("email"), jwt.getClaimAsString("name"), rol,
                jwt.getClaimAsString(com.ddsi.autenticacion.service.GestorUsuarios.ATRIBUTO_REFERENCIA));
    }
}
