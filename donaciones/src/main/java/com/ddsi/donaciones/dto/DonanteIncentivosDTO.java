package com.ddsi.donaciones.dto;


import java.util.UUID;

public class DonanteIncentivosDTO {
    private final UUID uuid;
    private final boolean mostrarInsignias;

    public DonanteIncentivosDTO(UUID uuid, boolean mostrarInsignias) {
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
