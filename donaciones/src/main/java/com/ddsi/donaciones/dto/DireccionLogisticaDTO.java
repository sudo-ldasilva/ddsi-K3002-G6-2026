package com.ddsi.donaciones.dto;

import java.util.UUID;

public class DireccionLogisticaDTO {
    private final UUID uuid;
    private final String direccion;
    private final String ciudad;
    private final String pais;

    public DireccionLogisticaDTO(UUID uuid, String direccion, String ciudad, String pais) {
        this.uuid = uuid;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.pais = pais;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getPais() {
        return pais;
    }
}
