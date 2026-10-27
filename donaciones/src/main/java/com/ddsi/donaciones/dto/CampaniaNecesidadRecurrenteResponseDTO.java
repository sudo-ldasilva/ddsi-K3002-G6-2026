package com.ddsi.donaciones.dto;

import java.util.List;
import java.util.UUID;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Periodo;

public class CampaniaNecesidadRecurrenteResponseDTO {
    private final UUID uuid;
    private final Periodo periodo;
    private final List<UUID> campanias;
    private final String descripcion;
    private final Boolean activo;
    private final List<NecesidadBaseDTO> necesidadesBase;
    private final UUID entidadBeneficiaria;

    public CampaniaNecesidadRecurrenteResponseDTO(UUID uuid, Periodo periodo, List<UUID> campanias, String descripcion, Boolean activo, List<NecesidadBaseDTO> necesidadesBase, UUID entidadBeneficiaria) {
        this.uuid = uuid;
        this.periodo = periodo;
        this.campanias = campanias;
        this.descripcion = descripcion;
        this.activo = activo;
        this.necesidadesBase = necesidadesBase;
        this.entidadBeneficiaria = entidadBeneficiaria;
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

    public List<UUID> getCampanias() {
        return campanias;
    }

    public Boolean getActivo() {
        return activo;
    }

    public UUID getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }
}
