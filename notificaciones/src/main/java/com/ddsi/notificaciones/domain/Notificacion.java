package com.ddsi.notificaciones.domain;

import java.util.ArrayList;
import com.ddsi.notificaciones.errors.NoMasContactosException;
import com.ddsi.notificaciones.errors.NoHayContactoEnviadoException;

public class Notificacion {
    private String mensaje;
    private ArrayList<ContactoDeNotificacion> contactos;
    private boolean enProceso; // Lo "agarra" un cron

    public Notificacion(String mensaje, ArrayList<ContactoDeNotificacion> contactos) {
        this.mensaje = mensaje;
        this.contactos = contactos;
        this.enProceso = false;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean getEnProceso() {
        return this.enProceso;
    }

    public void setEnProceso(boolean enProceso) {
        this.enProceso = enProceso;
    }

    public EstadoNotificacion getEstado() {
        if (contactos.stream().allMatch(c -> c.getEstado().equals(EstadoNotificacion.FALLIDA))) {
            return EstadoNotificacion.FALLIDA;
        }

        if (contactos.stream().anyMatch(c -> c.getEstado().equals(EstadoNotificacion.RECIBIDA))) {
            return EstadoNotificacion.RECIBIDA;
        }

        if (contactos.stream().anyMatch(c -> c.getEstado().equals(EstadoNotificacion.ENVIADA))) {
            return EstadoNotificacion.ENVIADA;
        }

        return EstadoNotificacion.PENDIENTE;
    }

    public ContactoDeNotificacion getSiguienteContactoAIntentar() {
        for (ContactoDeNotificacion cn : contactos) {
            if (cn.getEstado().equals(EstadoNotificacion.PENDIENTE)) return cn;
        }
        throw new NoMasContactosException();
    }

    public ContactoDeNotificacion getContactoEnviado() {
        for (ContactoDeNotificacion cn : contactos) {
            if (cn.getEstado().equals(EstadoNotificacion.ENVIADA)) return cn;
        }
        throw new NoHayContactoEnviadoException();
    }
}
