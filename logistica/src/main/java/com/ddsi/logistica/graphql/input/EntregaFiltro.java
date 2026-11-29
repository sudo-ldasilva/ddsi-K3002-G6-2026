package com.ddsi.logistica.graphql.input;

import com.ddsi.logistica.domain.Entregas.Estado;

/** Todos los campos son opcionales: los que no se envían no filtran. */
public record EntregaFiltro(
        Estado estado,
        String razonSocial,
        String patente) {
}
