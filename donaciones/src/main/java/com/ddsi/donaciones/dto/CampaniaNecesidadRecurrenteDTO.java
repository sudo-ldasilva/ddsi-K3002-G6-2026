package com.ddsi.donaciones.dto;

import java.util.ArrayList;
import java.util.UUID;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Periodo;

public class CampaniaNecesidadRecurrenteDTO {
    private UUID uuid;
    private Periodo periodo;
    private ArrayList<CampaniaNecesidadDTO> campanias;
    private String descripcion;
    private boolean activo;
    private ArrayList<NecesidadBaseDTO> necesidadesBase;

    public CampaniaNecesidadRecurrenteDTO(UUID uuid, Periodo periodo, ArrayList<CampaniaNecesidadDTO> campanias, String descripcion, boolean activo, ArrayList<NecesidadBaseDTO> necesidadesBase) /* throws Exception */ {
        this.uuid = uuid;
        this.periodo = periodo;
        this.campanias = campanias;
        this.descripcion = descripcion;
        this.activo = activo;
        this.necesidadesBase = necesidadesBase;
    }

    public ArrayList<NecesidadBaseDTO> getNecesidadesBase() {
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
    public void setPeriodo(Periodo periodo) {
        this.periodo = periodo;
    }

    public ArrayList<CampaniaNecesidadDTO> getCampanias() {
        return campanias;
    }

    public Boolean getActivo() {
        return activo;
    }

}
