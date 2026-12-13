package com.ddsi.notificaciones.service;

import com.ddsi.notificaciones.domain.Contacto;
import com.ddsi.notificaciones.dto.NotificacionRequestDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class NotificacionService {

    @Autowired
    private final GestorNotificaciones gestor;

    public NotificacionService(GestorNotificaciones gestor) {
        this.gestor = gestor;
    }

    public void enviar(NotificacionRequestDTO request) {
        gestor.crearNotificacion(request.getContactos(), request.getMensaje());
    }

    public boolean validar(NotificacionRequestDTO request) {
        if (request.getContactos() == null || request.getContactos().isEmpty()) return false;
        for (Contacto contacto : request.getContactos()) {
            if (contacto == null || contacto.getTipoContacto() == null) return false;
            if (contacto.getDireccion() == null || contacto.getDireccion().isBlank()) return false;
        }
        return request.getMensaje() != null && !request.getMensaje().isBlank();
    }

    public void procesarNotificaciones() {
        gestor.procesarNotificaciones();
    }

    /** Elimina los contactos indicados de las notificaciones históricas. */
    public void eliminarDatosContactos(Collection<String> direcciones) {
        gestor.eliminarDatosContactos(direcciones);
    }
}
