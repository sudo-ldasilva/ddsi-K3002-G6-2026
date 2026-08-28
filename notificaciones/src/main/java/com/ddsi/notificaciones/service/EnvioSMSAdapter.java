package com.ddsi.notificaciones.service;

public interface EnvioSMSAdapter {
    public void enviarSMS(String direccion, String mensaje);
}
