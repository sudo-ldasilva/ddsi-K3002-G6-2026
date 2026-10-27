package com.ddsi.donaciones.dto;

public class ContactoResponseDTO {
    private Long id;
    private String direccion;
    private String tipoContacto;

    public ContactoResponseDTO(Long id, String direccion, String tipoContacto) {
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
