package com.ddsi.logistica.repository;

import java.util.ArrayList;

import org.springframework.stereotype.Repository;

import com.ddsi.logistica.domain.Notificacion.Notificacion;

@Repository
public class NotificacionesRepository {

    private ArrayList<Notificacion> notificaciones;

    public NotificacionesRepository() {
        this.notificaciones = new ArrayList<>();
    }

    // public ArrayList<Notificacion> getNotificaciones() {
    //     return notificaciones;
    // }

    public ArrayList<Notificacion> getNotificacionesYEliminarlas() { // TODO Pensar en un mejor nombre
        ArrayList<Notificacion> notificaciones = this.notificaciones;
        this.notificaciones.clear();
        return notificaciones;
    }

    public void guardarNotificacion(Notificacion r) {
        this.notificaciones.add(r);
    }

}
