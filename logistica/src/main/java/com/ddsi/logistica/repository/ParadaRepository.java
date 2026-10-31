package com.ddsi.logistica.repository;

import java.util.UUID;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ddsi.logistica.domain.Rutas.Parada;

public interface ParadaRepository extends MongoRepository<Parada, UUID>  {
}
