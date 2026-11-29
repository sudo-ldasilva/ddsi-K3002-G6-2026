package com.ddsi.logistica.graphql.input;

import java.util.UUID;

import com.ddsi.logistica.domain.Entregas.Direccion;

public record DireccionInput(
        UUID uuid,
        String direccion,
        String ciudad,
        String pais,
        Double latitud,
        Double longitud) {

    public Direccion toDomain() {
        return new Direccion(
                uuid,
                direccion,
                ciudad,
                pais,
                latitud == null ? 0f : latitud.floatValue(),
                longitud == null ? 0f : longitud.floatValue());
    }
}
