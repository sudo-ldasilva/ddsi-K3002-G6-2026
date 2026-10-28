package com.ddsi.incentivos.dto;

public class ContactoRequestDTO {
    private String direccion;
    private String tipoContacto;

    public ContactoRequestDTO() { }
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

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setTipoContacto(String tipoContacto) {
        this.tipoContacto = tipoContacto;
    }
}
