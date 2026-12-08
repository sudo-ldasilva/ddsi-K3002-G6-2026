package com.ddsi.autenticacion.dto;

import jakarta.validation.constraints.NotBlank;

public record ReferenciaUsuarioDTO(@NotBlank String referenciaId) { }
