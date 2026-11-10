package com.ddsi.autenticacion.dto;

import com.ddsi.autenticacion.domain.Rol;

import java.time.Instant;

/** Token de Keycloak de la sesión actual junto con el rol del usuario. */
public record SesionResponseDTO(
        String accessToken,
        String tokenType,
        Instant expiraEn,
        String id,
        String email,
        String nombre,
        Rol rol,
        String referenciaId) { }
