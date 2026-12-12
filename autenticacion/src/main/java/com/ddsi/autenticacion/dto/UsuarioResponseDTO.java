package com.ddsi.autenticacion.dto;

import com.ddsi.autenticacion.domain.Rol;

import java.util.UUID;

/** referenciaId: UUID del donante o de la entidad beneficiaria, o patente del camión de un chofer. */
public record UsuarioResponseDTO(
        UUID id,
        String email,
        String nombre,
        Rol rol,
        String referenciaId,
        boolean activo) { }
