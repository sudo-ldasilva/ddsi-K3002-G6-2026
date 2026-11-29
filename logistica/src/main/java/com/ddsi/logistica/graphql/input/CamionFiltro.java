package com.ddsi.logistica.graphql.input;

/** Todos los campos son opcionales: los que no se envían no filtran. */
public record CamionFiltro(
        Boolean disponible,
        Double capacidadCargaMinima,
        Double capacidadVolumenMinima,
        Double alturaMaxima,
        Boolean incluirInactivos) {

    public boolean incluirInactivosONo() {
        return Boolean.TRUE.equals(incluirInactivos);
    }
}
