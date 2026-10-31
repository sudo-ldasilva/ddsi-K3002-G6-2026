package com.ddsi.logistica.repository;

import java.util.UUID;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ddsi.logistica.domain.Rutas.Ruta;

public interface RutaRepository extends MongoRepository<Ruta, UUID>  {
}
