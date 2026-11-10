package com.ddsi.autenticacion.dto;

import com.ddsi.autenticacion.domain.Rol;
import jakarta.validation.constraints.NotNull;

public record CambioRolDTO(@NotNull Rol rol) { }
