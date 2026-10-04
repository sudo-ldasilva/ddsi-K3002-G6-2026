package com.ddsi.donaciones.dto;

public class DestinatarioNotificacionDTO {
    private final String nombreIdentificatorio;
    private final String tipoContacto;
    private final String direccionContacto;

    public DestinatarioNotificacionDTO(String nombreIdentificatorio, String tipoContacto, String direccionContacto) {
        this.nombreIdentificatorio = nombreIdentificatorio;
        this.tipoContacto = tipoContacto;
        this.direccionContacto = direccionContacto;
    }

    public String getNombreIdentificatorio() {
        return nombreIdentificatorio;
    }

    public String getTipoContacto() {
        return tipoContacto;
    }

    public String getDireccionContacto() {
        return direccionContacto;
    }
}
