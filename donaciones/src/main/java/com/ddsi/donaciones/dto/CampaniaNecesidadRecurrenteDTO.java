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
    private String telefonoEntidadBeneficiaria;

    public CampaniaNecesidadRecurrenteDTO(UUID uuid, Periodo periodo, ArrayList<CampaniaNecesidadDTO> campanias, String descripcion, boolean activo, ArrayList<NecesidadBaseDTO> necesidadesBase, String telefonoEntidadBeneficiaria) {
        this.uuid = uuid;
        this.periodo = periodo;
        this.campanias = campanias;
        this.descripcion = descripcion;
        this.activo = activo;
        this.necesidadesBase = necesidadesBase;
        this.telefonoEntidadBeneficiaria = telefonoEntidadBeneficiaria;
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

    public String getTelefonoEntidadBeneficiaria() {
        return telefonoEntidadBeneficiaria;
    }
}
