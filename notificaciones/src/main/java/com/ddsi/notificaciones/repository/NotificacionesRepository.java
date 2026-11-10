package com.ddsi.notificaciones.repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificacionesRepository extends MongoRepository<Notificacion, UUID> {
    ArrayList<Notificacion> findByEnProcesoFalseAndEstadoNotIn(
        Collection<EstadoNotificacion> estados
    );

    List<Notificacion> findByDestinatarioOrderByFechaDesc(UUID destinatario);
}
