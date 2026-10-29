package com.ddsi.incentivos.dto;

public class ContactoRequestDTO {
    private final Long id;
    private final String direccion;
    private final String tipoContacto;

    public ContactoRequestDTO(Long id, String direccion, String tipoContacto) {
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
