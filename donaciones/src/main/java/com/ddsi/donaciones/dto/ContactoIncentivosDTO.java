package com.ddsi.donaciones.dto;

public class ContactoIncentivosDTO {
    private final Long id;
    private final String direccion;
    private final String tipoContacto;

    public ContactoIncentivosDTO(Long id, String direccion, String tipoContacto) {
        this.id = id;
        this.direccion = direccion;
        this.tipoContacto = tipoContacto;
    }

    public Long getId() {
        return id;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTipoContacto() {
        return tipoContacto;
    }
}
