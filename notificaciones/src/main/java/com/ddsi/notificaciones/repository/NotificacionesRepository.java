package com.ddsi.notificaciones.repository;

import java.util.ArrayList;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.EstadoNotificacion;

@Repository
public class NotificacionesRepository {

    private ArrayList<Notificacion> notificaciones = new ArrayList<>();

    public NotificacionesRepository() {

    }

    public void agregarNotificacion(Notificacion notif) {
        notificaciones.add(notif);
    }

    public ArrayList<Notificacion> getNotificacionesAProcesar() {
        ArrayList<Notificacion> notifs = notificaciones.stream()
                                                       .filter(n ->
                                                           !n.getEnProceso() && !(n.getEstado().equals(EstadoNotificacion.RECIBIDA) || n.getEstado().equals(EstadoNotificacion.FALLIDA))
                                                       )
                                                       .collect(Collectors.toCollection(ArrayList::new));
        for (Notificacion n : notifs) {
            System.out.println("Llega " + n.getMensaje() + " de tipo " + n.getSiguienteContactoAIntentar());
        }
        return notifs;
    }
}
