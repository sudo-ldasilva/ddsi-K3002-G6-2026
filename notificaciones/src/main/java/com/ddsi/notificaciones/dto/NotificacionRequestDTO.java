package com.ddsi.notificaciones.dto;
import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.notificaciones.domain.Contacto;

public class NotificacionRequestDTO {
    private ArrayList<Contacto> contactos;
    private String mensaje;
    // Opcional: a quién se le muestra la notificación en el front (GET /notificaciones?destinatario=)
    private UUID destinatario;

    public NotificacionRequestDTO() {}

    public NotificacionRequestDTO(ArrayList<Contacto> contactos, String mensaje) {
        this.contactos = contactos;
        this.mensaje = mensaje;
    }

    public NotificacionRequestDTO(ArrayList<Contacto> contactos, String mensaje, UUID destinatario) {
        this(contactos, mensaje);
        this.destinatario = destinatario;
    }

    public ArrayList<Contacto> getContactos() { return contactos; }
    public String getMensaje() { return mensaje; }
    public UUID getDestinatario() { return destinatario; }
}
