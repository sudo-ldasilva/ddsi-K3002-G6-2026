package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Contacto;

import java.util.List;
import java.util.UUID;

public class NotificacionRequestDTO {
    private final List<Contacto> contactos;
    private final String mensaje;
    private final UUID destinatario;

    public NotificacionRequestDTO(List<Contacto> contactos, String mensaje,  UUID destinatario) {
        this.contactos = contactos;
        this.mensaje = mensaje;
        this.destinatario = destinatario;
    }

    public List<Contacto> getContactos() {
        return contactos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public UUID getDestinatario() {
        return destinatario;
    }
}
