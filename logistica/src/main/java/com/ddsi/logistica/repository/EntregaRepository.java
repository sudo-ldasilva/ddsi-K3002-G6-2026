package com.ddsi.logistica.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;

public interface EntregaRepository extends MongoRepository<Entrega, UUID> {
    public List<Entrega> findAllByEstadoAndParadaIsNull(Estado estado);
    public List<Entrega> findByEstado(Estado estado);
    List<Entrega> findByEstadoAndUuidDonante(Estado estado, UUID uuidDonante);
    List<Entrega> findByEstadoAndUuidEntidad(Estado estado, UUID uuidEntidad);
    List<Entrega> findByUuidEntidad(UUID uuidEntidad);
}
