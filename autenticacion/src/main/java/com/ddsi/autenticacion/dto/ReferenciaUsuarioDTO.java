package com.ddsi.autenticacion.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReferenciaUsuarioDTO(@NotNull UUID referenciaId) { }
