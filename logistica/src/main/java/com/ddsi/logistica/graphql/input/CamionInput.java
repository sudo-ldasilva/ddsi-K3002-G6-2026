package com.ddsi.logistica.graphql.input;

public record CamionInput(
        String patente,
        double capacidadVolumen,
        double capacidadCarga,
        double altura,
        boolean disponible) {
}
