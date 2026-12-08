package com.ddsi.logistica.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Camion.Camion;

public class RutaDTO {
    private UUID uuid;
    private ArrayList<ParadaDTO> paradas;
    private Camion camion;
    private LocalDate fecha;

    public RutaDTO() { }
    public RutaDTO(UUID uuid, ArrayList<ParadaDTO> paradas, Camion camion, LocalDate fecha) {
        this.uuid = uuid;
        this.paradas = paradas;
        this.camion = camion;
        this.fecha = fecha;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.uuid;
    }

    public ArrayList<ParadaDTO> getParadas() {
        return paradas;
    }

    public Camion getCamion() {
        return camion;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public void setParadas(ArrayList<ParadaDTO> paradas) {
        this.paradas = paradas;
    }
}
