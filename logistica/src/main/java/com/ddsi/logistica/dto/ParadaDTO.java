package com.ddsi.logistica.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class ParadaDTO {
    private UUID uuid;
    private ArrayList<UUID> entregas;
    private UUID direccion;
    private UUID ruta;
    private boolean visitada;
    private LocalDateTime fechaVisita;

    public ParadaDTO() { }

    public ParadaDTO(UUID uuid, ArrayList<UUID> entregas, UUID direccion, UUID ruta) {
        this.uuid = uuid;
        this.entregas = entregas;
        this.direccion = direccion;
        this.ruta = ruta;
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.uuid;
    }

    public void setRuta(UUID ruta) {
        this.ruta = ruta;
    }

    public UUID getRuta() {
        return this.ruta;
    }

    public ArrayList<UUID> getEntregas() {
        return entregas;
    }

    public UUID getDireccion() {
        return direccion;
    }

    public void setDireccion(UUID direccion) {
        this.direccion = direccion;
    }

    public boolean isVisitada() {
        return visitada;
    }

    public void setVisitada(boolean visitada) {
        this.visitada = visitada;
    }

    public LocalDateTime getFechaVisita() {
        return fechaVisita;
    }

    public void setFechaVisita(LocalDateTime fechaVisita) {
        this.fechaVisita = fechaVisita;
    }
}
