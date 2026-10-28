package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Periodo;

import java.util.List;

public class CampaniaNecesidadRecurrenteRequestDTO {
    private final Periodo periodo;
    private final String descripcion;
    private final List<NecesidadBaseDTO> necesidadesBase;
    private final Boolean activo;

    public CampaniaNecesidadRecurrenteRequestDTO(Periodo periodo, String descripcion, List<NecesidadBaseDTO> necesidadesBase,  Boolean activo) {
        this.periodo = periodo;
        this.descripcion = descripcion;
        this.necesidadesBase = necesidadesBase;
        this.activo = activo;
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

    public Boolean getActivo() {
        return activo;
    }
}
