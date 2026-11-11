package com.ddsi.notificaciones.dto;
import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.notificaciones.domain.Contacto;

public class NotificacionRequestDTO {
    private ArrayList<Contacto> contactos;
    private String mensaje;
    private UUID destinatario;

    public NotificacionRequestDTO() {}

    public NotificacionRequestDTO(ArrayList<Contacto> contactos, String mensaje, UUID destinatario) {
        this.contactos = contactos;
        this.mensaje = mensaje;
        this.destinatario = destinatario;
    }

    public ArrayList<Contacto> getContactos() { return contactos; }
    public String getMensaje() { return mensaje; }
    public UUID getDestinatario() { return destinatario; }
}
