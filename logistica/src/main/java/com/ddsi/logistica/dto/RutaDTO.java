package com.ddsi.logistica.dto;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Camion.Camion;

public class RutaDTO {
    private UUID uuid;
    private ArrayList<ParadaDTO> paradas;
    private Camion camion;

    public RutaDTO() { }
    public RutaDTO(UUID uuid, ArrayList<ParadaDTO> paradas, Camion camion) {
        this.uuid = uuid;
        this.paradas = paradas;
        this.camion = camion;
    }

    public UUID getUUID() {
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
