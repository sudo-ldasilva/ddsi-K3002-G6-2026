package com.ddsi.incentivos.dto;

import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public class DonanteResponseDTO {
    private final UUID uuid;
    private final String nombre;
    private final Categoria categoriaActual;
    private final int indiceMisionActual;
    private final List<Insignia> insignias;
    private final boolean mostrarInsignias;

    public DonanteResponseDTO(UUID uuid, String nombre, Categoria categoriaActual, int indiceMisionActual, List<Insignia> insignias, boolean mostrarInsignias) {
        this.uuid = uuid;
        this.nombre = nombre;
        this.categoriaActual = categoriaActual;
        this.indiceMisionActual = indiceMisionActual;
        this.insignias = insignias;
        this.mostrarInsignias = mostrarInsignias;
    }

    public DonanteResponseDTO(Donante donante) {
        this.uuid = donante.getUuid();
        this.nombre = donante.getNombre();
        this.categoriaActual = donante.getCategoriaActual();
        this.indiceMisionActual = donante.getIndiceMisionActual();
        this.insignias = donante.getInsignias();
        this.mostrarInsignias = donante.mostrarInsignias();
    }

    // Sin @JsonProperty, Jackson 3 lo serializa como "UUID" y el front (que lee "uuid") no encuentra al donante
    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.uuid;
    }

    public String getNombre() {
        return this.nombre;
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

    public boolean getMostrarInsignias() {
        return this.mostrarInsignias;
    }

}
