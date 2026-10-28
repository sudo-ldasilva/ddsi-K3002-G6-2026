package com.ddsi.incentivos.dto;

import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Donante.Donante;

import java.util.List;
import java.util.UUID;

public class DonanteResponseDTO {
    private UUID uuid;
    private Categoria categoriaActual;
    private int indiceMisionActual;
    private List<Insignia> insignias;
    private boolean mostrarInsignias;

    public DonanteResponseDTO(UUID uuid, Categoria categoriaActual, int indiceMisionActual, List<Insignia> insignias, boolean mostrarInsignias) {
        this.uuid = uuid;
        this.categoriaActual = categoriaActual;
        this.indiceMisionActual = indiceMisionActual;
        this.insignias = insignias;
        this.mostrarInsignias = mostrarInsignias;
    }

    public DonanteResponseDTO(Donante donante) {
        this.uuid = donante.getUUID();
        this.categoriaActual = donante.getCategoriaActual();
        this.indiceMisionActual = donante.getIndiceMisionActual();
        this.insignias = donante.getInsignias();
        this.mostrarInsignias = donante.mostrarInsignias();
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public int getIndiceMisionActual() {
        return this.indiceMisionActual;
    }

    public Categoria getCategoriaActual() {
        return this.categoriaActual;
    }

    public List<Insignia> getInsignias() {
        return this.insignias;
    }

    public void agregarInsignia(Insignia insignia) {
        insignias.add(insignia);
    }

    public boolean mostrarInsignias() {
        return this.mostrarInsignias;
    }

    public void setMostrarInsignias() {
        this.mostrarInsignias = true;
    }
}
