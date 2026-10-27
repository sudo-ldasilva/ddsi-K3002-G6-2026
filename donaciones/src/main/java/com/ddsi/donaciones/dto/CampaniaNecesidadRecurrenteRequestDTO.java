package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Periodo;

import java.util.List;

public class CampaniaNecesidadRecurrenteRequestDTO {
    private final Periodo periodo;
    private final String descripcion;
    private final List<NecesidadBaseDTO> necesidadesBase;

    public CampaniaNecesidadRecurrenteRequestDTO(Periodo periodo, String descripcion, List<NecesidadBaseDTO> necesidadesBase) {
        this.periodo = periodo;
        this.descripcion = descripcion;
        this.necesidadesBase = necesidadesBase;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<NecesidadBaseDTO> getNecesidadesBase() {
        return necesidadesBase;
    }
}
