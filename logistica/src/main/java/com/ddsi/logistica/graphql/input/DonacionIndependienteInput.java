package com.ddsi.logistica.graphql.input;

import java.util.UUID;

import com.ddsi.logistica.dto.DonacionIndependienteDTO;

public record DonacionIndependienteInput(
        UUID uuid,
        double peso,
        double volumen,
        UUID uuidEntidad,
        String razonSocial,
        DireccionInput direccionEntidad,
        DireccionInput direccionDeposito) {

    public DonacionIndependienteDTO toDTO() {
        return new DonacionIndependienteDTO(
                uuid,
                (float) peso,
                (float) volumen,
                uuidEntidad,
                razonSocial,
                direccionEntidad.toDomain(),
                direccionDeposito.toDomain());
    }
}
