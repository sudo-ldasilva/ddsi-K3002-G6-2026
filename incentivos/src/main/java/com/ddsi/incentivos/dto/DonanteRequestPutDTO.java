package com.ddsi.incentivos.dto;

public class DonanteRequestPutDTO {
    private final String nombre;

    public DonanteRequestPutDTO(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return this.nombre;
    }

}
