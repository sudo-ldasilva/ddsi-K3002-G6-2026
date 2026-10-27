package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class CampaniaNecesidadResponseDTO {
    private final UUID uuid;
    private final String tipo;
    private final List<NecesidadIndividualResponseDTO> necesidades;
    private final String descripcion;
    private final LocalDate fechaInicio;
    private final String situacionExcepcional;
    private final UUID entidadBeneficiaria;
    private final UUID campaniaRecurrente;

    public CampaniaNecesidadResponseDTO(UUID uuid, String tipo, List<NecesidadIndividualResponseDTO> necesidades, String descripcion, LocalDate fechaInicio, String situacionExcepcional, UUID entidadBeneficiaria, UUID campaniaRecurrente) {
        this.uuid = uuid;
        this.tipo = tipo;
        this.necesidades = necesidades;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.situacionExcepcional = situacionExcepcional;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.campaniaRecurrente = campaniaRecurrente;
    }

    public UUID getUuid() {
        return uuid;
    }
    public String getTipo() {
        return tipo;
    }
    public List<NecesidadIndividualResponseDTO> getNecesidades() {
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
    public UUID getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }
    public UUID getCampaniaRecurrente() {
        return campaniaRecurrente;
    }
}
