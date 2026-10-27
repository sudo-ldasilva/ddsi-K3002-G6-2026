package com.ddsi.donaciones.dto;

import java.util.List;

public class CampaniaNecesidadRequestDTO {
    private final List<NecesidadIndividualRequestDTO> necesidades;
    private final String descripcion;
    private final String situacionExcepcional;

    public CampaniaNecesidadRequestDTO(List<NecesidadIndividualRequestDTO> necesidades, String descripcion, String situacionExcepcional) {
        this.necesidades = necesidades;
        this.descripcion = descripcion;
        this.situacionExcepcional = situacionExcepcional;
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
}
