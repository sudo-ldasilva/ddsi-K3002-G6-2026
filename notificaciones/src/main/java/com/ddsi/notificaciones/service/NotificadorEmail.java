package com.ddsi.notificaciones.service;

import org.springframework.stereotype.Service;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;

@Service
public class NotificadorEmail implements NotificadorStrategy {
    private final EnvioEmailAdapter adapter;

    public NotificadorEmail(EnvioEmailAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    public void enviarMensaje(Notificacion notificacion, ContactoDeNotificacion contacto) {
        try {
            String id = adapter.enviarMail(contacto.getContacto().getDireccion(), notificacion.getMensaje());
            contacto.setIdExternal(id);
            contacto.setEstado(EstadoNotificacion.ENVIADA);
        } catch (Exception e) {
            e.printStackTrace(); // TODO Borrar
            contacto.setEstado(EstadoNotificacion.FALLIDA);
        }
    }

    @Override
    public void confirmarRecepcion(ContactoDeNotificacion contacto) {
        EstadoNotificacion estado = adapter.confirmarRecepcion(contacto);
        contacto.setEstado(estado);
    }

    @Override
    public TipoContacto getTipo(){return TipoContacto.MAIL;}
}
