package com.ddsi.donaciones.dto;

public class ContactoRequestDTO {
    private String direccion;
    private String tipoContacto;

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
