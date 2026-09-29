package com.ddsi.notificaciones.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;

@Service
public class NotificadorSMS implements NotificadorStrategy {

    private final EnvioSMSAdapter adapter;

    public NotificadorSMS(EnvioSMSAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    public void enviarMensaje(Notificacion notificacion, ContactoDeNotificacion contacto) {
        try {
            String id = adapter.enviarSMS(contacto.getContacto().getDireccion(), notificacion.getMensaje());
            contacto.setIdExternal(id);
            contacto.setEstado(EstadoNotificacion.ENVIADA);
        } catch (Exception e) {
            contacto.setEstado(EstadoNotificacion.FALLIDA);
        }
    }

    @Override
    public void confirmarRecepcion(ContactoDeNotificacion contacto) {
        EstadoNotificacion estado = adapter.confirmarRecepcion(contacto);
        contacto.setEstado(estado);
    }

    @Override
    public TipoContacto getTipo() {
        return TipoContacto.SMS;
    }
}
