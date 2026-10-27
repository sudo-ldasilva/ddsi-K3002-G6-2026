package com.ddsi.donaciones.dto;

import java.util.List;
import java.util.UUID;

public class CampaniaNecesidadRequestDTO {
    private final String tipo;
    private final List<NecesidadIndividualRequestDTO> necesidades;
    private final String descripcion;
    private final String situacionExcepcional;
    private final UUID entidadBeneficiaria;
    private final UUID campaniaRecurrente;

    public CampaniaNecesidadRequestDTO(String tipo, List<NecesidadIndividualRequestDTO> necesidades, String descripcion, String situacionExcepcional, UUID entidadBeneficiaria, UUID campaniaRecurrente) {
        this.tipo = tipo;
        this.necesidades = necesidades;
        this.descripcion = descripcion;
        this.situacionExcepcional = situacionExcepcional;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.campaniaRecurrente = campaniaRecurrente;
    }

    public String getTipo() {
        return tipo;
    }

    public List<NecesidadIndividualRequestDTO> getNecesidades() {
        return necesidades;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getSituacionExcepcional() {
        return situacionExcepcional;
    }

    public UUID getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }

    public UUID getCampaniaRecurrente() {
        return campaniaRecurrente;
    }
}
