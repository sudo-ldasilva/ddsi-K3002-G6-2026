package com.ddsi.logistica.dto;

import java.util.ArrayList;
import java.util.UUID;

public class ParadaDTO {
    private UUID uuid;
    private ArrayList<UUID> entregas;
    private UUID direccion;
    private boolean visitada;
    private UUID ruta;

    public ParadaDTO() { }

    public ParadaDTO(UUID uuid, ArrayList<UUID> entregas, UUID direccion, boolean visitada, UUID ruta) {
        this.uuid = uuid;
        this.entregas = entregas;
        this.direccion = direccion;
        this.visitada = visitada;
        this.ruta = ruta;
    }

    public UUID getUUID() {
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

    public boolean getVisitada() {
        return visitada;
    }

    public void setVisitada(boolean visitada) {
        this.visitada = visitada;
    }
}
