package com.ddsi.logistica.graphql.input;

public record CamionUpdateInput(
        double capacidadVolumen,
        double capacidadCarga,
        double altura,
        boolean disponible) {
}
