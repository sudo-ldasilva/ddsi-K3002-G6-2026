package com.ddsi.autenticacion.dto;

import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.domain.Usuario;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record UsuarioResponseDTO(
        UUID id,
        String email,
        String nombre,
        Set<Rol> roles,
        UUID referenciaId,
        boolean activo,
        boolean vinculadoKeycloak,
        LocalDateTime creadoEn,
        LocalDateTime ultimoIngreso) {

    public static UsuarioResponseDTO desde(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getRoles(),
                usuario.getReferenciaId(),
                usuario.isActivo(),
                usuario.getKeycloakId() != null,
                usuario.getCreadoEn(),
                usuario.getUltimoIngreso());
    }
}
