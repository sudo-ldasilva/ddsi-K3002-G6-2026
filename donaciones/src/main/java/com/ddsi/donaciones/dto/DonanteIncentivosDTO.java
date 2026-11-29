package com.ddsi.donaciones.dto;


import java.util.UUID;

public class DonanteIncentivosDTO {
    private final UUID uuid;
    private final String nombre;

    public DonanteIncentivosDTO(UUID uuid, String nombre) {
        this.uuid = uuid;
        this.nombre = nombre;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getNombre() {
        return nombre;
    }

}
