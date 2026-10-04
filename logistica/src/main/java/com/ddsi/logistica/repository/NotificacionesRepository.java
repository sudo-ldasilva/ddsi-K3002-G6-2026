package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Notificacion.Notificacion;

import java.util.UUID;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificacionesRepository extends MongoRepository<Notificacion, UUID>  {
}
