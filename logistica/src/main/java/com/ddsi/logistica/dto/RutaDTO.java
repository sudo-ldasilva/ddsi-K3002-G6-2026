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

    // Seguimiento del recorrido
    private boolean iniciada;
    private boolean finalizada;
    private UUID siguienteParada;
    private UUID ultimaParadaVisitada;
    private Boolean camionDisponibleAlFinalizar;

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

    public boolean isIniciada() {
        return iniciada;
    }

    public void setIniciada(boolean iniciada) {
        this.iniciada = iniciada;
    }

    public boolean isFinalizada() {
        return finalizada;
    }

    public void setFinalizada(boolean finalizada) {
        this.finalizada = finalizada;
    }

    public UUID getSiguienteParada() {
        return siguienteParada;
    }

    public void setSiguienteParada(UUID siguienteParada) {
        this.siguienteParada = siguienteParada;
    }

    public UUID getUltimaParadaVisitada() {
        return ultimaParadaVisitada;
    }

    public void setUltimaParadaVisitada(UUID ultimaParadaVisitada) {
        this.ultimaParadaVisitada = ultimaParadaVisitada;
    }

    public Boolean getCamionDisponibleAlFinalizar() {
        return camionDisponibleAlFinalizar;
    }

    public void setCamionDisponibleAlFinalizar(Boolean camionDisponibleAlFinalizar) {
        this.camionDisponibleAlFinalizar = camionDisponibleAlFinalizar;
    }
}
