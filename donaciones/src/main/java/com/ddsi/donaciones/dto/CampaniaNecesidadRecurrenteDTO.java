package com.ddsi.donaciones.dto;

import java.util.List;
import java.util.UUID;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Periodo;

public class CampaniaNecesidadRecurrenteDTO {
    private final UUID uuid;
    private final Periodo periodo;
    private final List<CampaniaNecesidadDTO> campanias;
    private final String descripcion;
    private final Boolean activo;
    private final List<NecesidadBaseDTO> necesidadesBase;
    private final String telefonoEntidadBeneficiaria;

    public CampaniaNecesidadRecurrenteDTO(UUID uuid, Periodo periodo, List<CampaniaNecesidadDTO> campanias, String descripcion, Boolean activo, List<NecesidadBaseDTO> necesidadesBase, String telefonoEntidadBeneficiaria) {
        this.uuid = uuid;
        this.periodo = periodo;
        this.campanias = campanias;
        this.descripcion = descripcion;
        this.activo = activo;
        this.necesidadesBase = necesidadesBase;
        this.telefonoEntidadBeneficiaria = telefonoEntidadBeneficiaria;
    }

    public List<NecesidadBaseDTO> getNecesidadesBase() {
        return necesidadesBase;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public List<CampaniaNecesidadDTO> getCampanias() {
        return campanias;
    }

    public Boolean getActivo() {
        return activo;
    }

    public String getTelefonoEntidadBeneficiaria() {
        return telefonoEntidadBeneficiaria;
    }
}
