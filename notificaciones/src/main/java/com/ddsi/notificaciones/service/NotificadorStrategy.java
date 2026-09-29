package com.ddsi.notificaciones.service;

import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;

public interface NotificadorStrategy {
    public void enviarMensaje(Notificacion notificacion, ContactoDeNotificacion contacto);
    public void confirmarRecepcion(ContactoDeNotificacion contacto);
    public TipoContacto getTipo();
}
