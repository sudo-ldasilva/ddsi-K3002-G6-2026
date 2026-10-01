package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Notificacion.Notificacion;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionesRepository extends JpaRepository<Notificacion, UUID>  {
}
