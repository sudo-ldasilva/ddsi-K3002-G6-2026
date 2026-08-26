package com.ddsi.logistica.domain;

import com.ddsi.logistica.dto.DireccionDTO;

public class Direccion {
    private String direccion;
    private float latitud;
    private float longitud;

    public Direccion(String direccion, float latitud, float longitud) {
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getDireccion() {
        return direccion;
    }

    public float getLatitud() {
        return latitud;
    }

    public float getLongitud() {
        return longitud;
    }

    public DireccionDTO toDTO(){
        return new DireccionDTO(this.latitud, this.longitud);
    }
}
