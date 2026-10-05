package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class CampaniaNecesidadDTO {
    private final UUID uuid;
    private final String tipo;
    private final List<NecesidadIndividualDTO> necesidades;
    private final String descripcion;
    private final LocalDate fechaInicio;
    private final String situacionExcepcional;
    private final String telefonoEntidadBeneficiaria;
    private final UUID campaniaRecurrente;
    private final Boolean activo;

    public CampaniaNecesidadDTO(UUID uuid, String tipo, List<NecesidadIndividualDTO> necesidades, String descripcion, LocalDate fechaInicio, String situacionExcepcional, String telefonoEntidadBeneficiaria, UUID campaniaRecurrente, Boolean activo) {
        this.uuid = uuid;
        this.tipo = tipo;
        this.necesidades = necesidades;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.situacionExcepcional = situacionExcepcional;
        this.telefonoEntidadBeneficiaria = telefonoEntidadBeneficiaria;
        this.campaniaRecurrente = campaniaRecurrente;
        this.activo = activo;
    }

    public UUID getUuid() {
        return uuid;
    }
    public String getTipo() {
        return tipo;
    }
    public List<NecesidadIndividualDTO> getNecesidades() {
        return necesidades;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public LocalDate getFechaInicio() {
        return fechaInicio;
    }
    public String getSituacionExcepcional() {
        return situacionExcepcional;
    }
    public String getTelefonoEntidadBeneficiaria() {
        return telefonoEntidadBeneficiaria;
    }
    public UUID getCampaniaRecurrente() {
        return campaniaRecurrente;
    }
    public Boolean isActivo() {
        return activo;
    }
}
