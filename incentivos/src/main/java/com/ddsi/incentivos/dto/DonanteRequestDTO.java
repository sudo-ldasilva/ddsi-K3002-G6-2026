package com.ddsi.incentivos.dto;

import com.ddsi.incentivos.domain.Donante.Donante;

import java.util.UUID;

public class DonanteRequestDTO {
    private UUID uuid;
    private boolean mostrarInsignias;

    public DonanteRequestDTO() { }
    public DonanteRequestDTO(UUID uuid, boolean mostrarInsignias) {
        this.uuid = uuid;
        this.mostrarInsignias = mostrarInsignias;
    }

    public DonanteRequestDTO(Donante donante) {
        this.uuid = donante.getUUID();
        this.mostrarInsignias = donante.mostrarInsignias();
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public boolean getMostrarInsignias() {
        return this.mostrarInsignias;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public void setMostrarInsignias(boolean mostrarInsignias) {
        this.mostrarInsignias = mostrarInsignias;
    }
}
