package com.ddsi.incentivos.domain.Donante;

public class Contacto {
    private String direccion;
    private String tipoContacto;

    public Contacto(String direccion, String tipoContacto) {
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
