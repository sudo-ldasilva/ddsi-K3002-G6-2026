package com.ddsi.logistica.dto;

import java.util.UUID;

public class DireccionDTO {
    private UUID uuid;
    private String direccion;
    private String ciudad;
    private String pais;

    public DireccionDTO() { }

    public DireccionDTO(UUID uuid, String direccion, String ciudad, String pais) {
        this.uuid = uuid;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.pais = pais;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getPais() {
        return pais;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }
}
