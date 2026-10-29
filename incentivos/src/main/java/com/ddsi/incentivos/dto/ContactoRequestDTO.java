package com.ddsi.incentivos.dto;

public class ContactoRequestDTO {
    private final String direccion;
    private final String tipoContacto;

    public ContactoRequestDTO(String direccion, String tipoContacto) {
        this.direccion = direccion;
        this.tipoContacto = tipoContacto;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTipoContacto() {
        return tipoContacto;
    }
}
