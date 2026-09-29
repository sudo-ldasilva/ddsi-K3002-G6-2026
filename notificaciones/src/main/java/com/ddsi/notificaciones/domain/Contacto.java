package com.ddsi.notificaciones.domain;

public class Contacto {
    private TipoContacto tipoContacto;
    private String direccion;

    public Contacto() {}

    public Contacto(TipoContacto tipoContacto, String direccion) {
        this.tipoContacto = tipoContacto;
        this.direccion = direccion;
    }

    public TipoContacto getTipoContacto() { return tipoContacto; }
    public String getDireccion() { return direccion; }
}
