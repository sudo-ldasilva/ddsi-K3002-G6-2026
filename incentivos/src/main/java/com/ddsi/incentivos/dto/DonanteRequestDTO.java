package com.ddsi.incentivos.dto;


import java.util.UUID;

public class DonanteRequestDTO {
    private final UUID uuid;
    private final String nombre;
    private final boolean mostrarInsignias;

    public DonanteRequestDTO(UUID uuid, String nombre, boolean mostrarInsignias) {
        this.nombre = nombre;
        this.uuid = uuid;
        this.mostrarInsignias = mostrarInsignias;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getNombre() {
        return this.nombre;
    }

    public boolean getMostrarInsignias() {
        return this.mostrarInsignias;
    }

}
