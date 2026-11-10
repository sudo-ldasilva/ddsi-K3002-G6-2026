package com.ddsi.autenticacion.dto;

import com.ddsi.autenticacion.domain.Rol;

import java.util.UUID;

public record UsuarioResponseDTO(
        UUID id,
        String email,
        String nombre,
        Rol rol,
        UUID referenciaId,
        boolean activo) { }