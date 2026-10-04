package com.ddsi.logistica.dto;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Entregas.Direccion;

public class ParadaDTO {
    private UUID uuid;
    private int nroOrden;
    private ArrayList<UUID> entregas;
    private Direccion direccion;
    private boolean visitada;
    private UUID ruta;

    public ParadaDTO() { }

    public ParadaDTO(UUID uuid, int nroOrden, ArrayList<UUID> entregas, Direccion direccion, boolean visitada, UUID ruta) {
        this.uuid = uuid;
        this.nroOrden = nroOrden;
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

    public int getNroOrden() {
        return nroOrden;
    }

    public ArrayList<UUID> getEntregas() {
        return entregas;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    public boolean getVisitada() {
        return visitada;
    }

    public void setVisitada(boolean visitada) {
        this.visitada = visitada;
    }
}
