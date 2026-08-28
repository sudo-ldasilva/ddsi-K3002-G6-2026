package com.ddsi.notificaciones.service;

import org.springframework.stereotype.Service;

import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;

@Service
public class NotificadorWsp implements NotificadorStrategy {

    private final EnvioWhatsAppAdapter adapter;

    public NotificadorWsp(EnvioWhatsAppAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    public void enviarMensaje(Notificacion notificacion) {
        adapter.enviarWsp(notificacion.getDirecion(), notificacion.getMensaje());
        notificacion.setEstaCompletada(true);
    }

    @Override
    public TipoContacto getTipo() {
        return TipoContacto.WHATSAPP;
    }
}
