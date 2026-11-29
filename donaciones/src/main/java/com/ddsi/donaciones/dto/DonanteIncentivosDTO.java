package com.ddsi.donaciones.dto;


import java.util.UUID;

public class DonanteIncentivosDTO {
    private final UUID uuid;
    private final String nombre;
    private final boolean mostrarInsignias;

    public DonanteIncentivosDTO(UUID uuid, String nombre, boolean mostrarInsignias) {
        this.uuid = uuid;
        this.nombre = nombre;
        this.mostrarInsignias = mostrarInsignias;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean getMostrarInsignias() {
        return this.mostrarInsignias;
    }

}
