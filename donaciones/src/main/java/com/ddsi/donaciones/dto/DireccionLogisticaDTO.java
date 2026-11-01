package com.ddsi.donaciones.dto;

import java.util.UUID;

public class DireccionLogisticaDTO {
    private final UUID uuid;
    private final String direccion;
    private final String ciudad;
    private final String pais;
    private final float latitud;
    private final float longitud;

    public DireccionLogisticaDTO(UUID uuid, String direccion, String ciudad, String pais, float latitud, float longitud) {
        this.uuid = uuid;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.pais = pais;
        this.latitud = latitud;
        this.longitud = longitud;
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

    public float getLatitud() {
        return latitud;
    }

    public float getLongitud() {
        return longitud;
    }
}
