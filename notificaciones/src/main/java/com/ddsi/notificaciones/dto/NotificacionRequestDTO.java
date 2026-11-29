package com.ddsi.notificaciones.dto;
import java.util.ArrayList;

import com.ddsi.notificaciones.domain.Contacto;

public class NotificacionRequestDTO {
    private ArrayList<Contacto> contactos;
    private String mensaje;

    public NotificacionRequestDTO() {}

    public NotificacionRequestDTO(ArrayList<Contacto> contactos, String mensaje) {
        this.contactos = contactos;
        this.mensaje = mensaje;
    }

    public ArrayList<Contacto> getContactos() { return contactos; }
    public String getMensaje() { return mensaje; }
}
