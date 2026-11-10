package com.ddsi.autenticacion.dto;

import com.ddsi.autenticacion.domain.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UsuarioRequestDTO(
        @NotBlank @Email @Size(max = 100) String email,
        @Size(max = 100) String nombre,
        @NotNull Rol rol,
        UUID referenciaId) { }
