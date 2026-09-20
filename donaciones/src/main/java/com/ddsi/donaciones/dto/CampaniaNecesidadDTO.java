package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class CampaniaNecesidadDTO {
    private UUID uuid;
    private String tipo;
    private ArrayList<NecesidadIndividualDTO> necesidades;
    private String descripcion;
    private LocalDate fechaInicio;
    private String situacionExcepcional;
    private String telefonoEntidadBeneficiaria;
    private UUID campaniaRecurrente;

    public CampaniaNecesidadDTO() {}

    public CampaniaNecesidadDTO(UUID uuid, String tipo, ArrayList<NecesidadIndividualDTO> necesidades, String descripcion, LocalDate fechaInicio, String situacionExcepcional, String telefonoEntidadBeneficiaria, UUID campaniaRecurrente) {
        this.uuid = uuid;
        this.tipo = tipo;
        this.necesidades = necesidades;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.situacionExcepcional = situacionExcepcional;
        this.telefonoEntidadBeneficiaria = telefonoEntidadBeneficiaria;
        this.campaniaRecurrente = campaniaRecurrente;
    }

    public UUID getUuid() {
        return uuid;
    }
    public String getTipo() {
        return tipo;
    }
    public ArrayList<NecesidadIndividualDTO> getNecesidades() {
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
}
