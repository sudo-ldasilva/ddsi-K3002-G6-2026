package com.ddsi.donaciones.dto;

public class DonanteIncentivosPutDTO {
    private final String nombre;

    public DonanteIncentivosPutDTO(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return this.nombre;
    }

}
