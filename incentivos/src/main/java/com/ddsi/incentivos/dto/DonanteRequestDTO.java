package com.ddsi.incentivos.dto;


import java.util.UUID;

public class DonanteRequestDTO {
    private final UUID uuid;
    private final boolean mostrarInsignias;

    public DonanteRequestDTO(UUID uuid, boolean mostrarInsignias) {
        this.uuid = uuid;
        this.mostrarInsignias = mostrarInsignias;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public boolean getMostrarInsignias() {
        return this.mostrarInsignias;
    }

}
