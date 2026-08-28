package com.ddsi.notificaciones.service;

import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;

public interface NotificadorStrategy {
    public void enviarMensaje(Notificacion notificacion);
    public TipoContacto getTipo();
}
