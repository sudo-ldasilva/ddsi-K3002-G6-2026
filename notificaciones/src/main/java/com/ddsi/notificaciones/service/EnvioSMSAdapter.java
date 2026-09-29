package com.ddsi.notificaciones.service;

import com.ddsi.notificaciones.domain.ContactoDeNotificacion;
import com.ddsi.notificaciones.domain.EstadoNotificacion;

public interface EnvioSMSAdapter {
    public String enviarSMS(String direccion, String mensaje);
    public EstadoNotificacion confirmarRecepcion(ContactoDeNotificacion contacto);
}
