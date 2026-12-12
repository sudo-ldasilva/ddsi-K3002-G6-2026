package com.ddsi.autenticacion.dto;

import com.ddsi.autenticacion.domain.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Alta de un usuario. referenciaId vincula la cuenta con su registro en el sistema:
 * el UUID del donante o de la entidad beneficiaria, o la patente del camión en el caso de un chofer.
 */
public record UsuarioRequestDTO(
        @NotBlank @Email @Size(max = 100) String email,
        @Size(max = 100) String nombre,
        @NotNull Rol rol,
        @Size(max = 100) String referenciaId) { }
