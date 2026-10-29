package com.ddsi.incentivos.dto;

import com.ddsi.incentivos.domain.Donante.Contacto;

import java.util.List;

public class NotificacionRequestDTO {
    private final List<Contacto> contactos;
    private final String mensaje;

    public NotificacionRequestDTO(List<Contacto> contactos, String mensaje) {
        this.contactos = contactos;
        this.mensaje = mensaje;
    }

    public List<Contacto> getContactos() {
        return contactos;
    }

    public String getMensaje() {
        return mensaje;
    }

}
