package com.ddsi.incentivos.dto;


import java.util.UUID;

public class DonanteRequestDTO {
    private final UUID uuid;
    private final String nombre;

    public DonanteRequestDTO(UUID uuid, String nombre) {
        this.nombre = nombre;
        this.uuid = uuid;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getNombre() {
        return this.nombre;
    }

}
