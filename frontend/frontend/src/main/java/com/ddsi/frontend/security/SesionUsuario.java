package com.ddsi.frontend.security;

import java.io.Serializable;
import java.time.Instant;

/**
 * Sesión del usuario en el frontend.
 * Se obtiene del servicio de autenticación (GET /sesion), que es el único que habla con Keycloak.
 * El access token se guarda del lado del servidor y se reenvía a las APIs como Bearer.
 */
public record SesionUsuario(
        String accessToken,
        String tokenType,
        Instant expiraEn,
        String id,
        String email,
        String nombre,
        String rol,
        String referenciaId) implements Serializable {

    private static final long serialVersionUID = 1L;
}
