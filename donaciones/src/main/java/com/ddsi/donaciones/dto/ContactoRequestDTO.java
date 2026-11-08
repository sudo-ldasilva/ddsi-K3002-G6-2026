package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.TipoContacto;

public class ContactoRequestDTO {
    private String direccion;
    private TipoContacto tipoContacto;

    public ContactoRequestDTO(String direccion, TipoContacto tipoContacto) {
        this.direccion = direccion;
        this.tipoContacto = tipoContacto;
    }

    public String getDireccion() {
        return direccion;
    }

    public TipoContacto getTipoContacto() {
        return tipoContacto;
    }
}
