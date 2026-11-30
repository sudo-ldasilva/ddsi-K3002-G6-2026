package com.ddsi.logistica.graphql.input;

import java.util.UUID;

import com.ddsi.logistica.dto.DonacionIndependienteDTO;

public record DonacionIndependienteInput(
        UUID uuid,
        double peso,
        double volumen,
        String razonSocial,
        UUID uuidEntidad,
        UUID uuidDonante,
        DireccionInput direccionEntidad,
        DireccionInput direccionDeposito) {

    public DonacionIndependienteDTO toDTO() {
        return new DonacionIndependienteDTO(
                uuid,
                (float) peso,
                (float) volumen,
                uuidEntidad,
                uuidDonante,
                razonSocial,
                direccionEntidad.toDomain(),
                direccionDeposito.toDomain());
    }
}
