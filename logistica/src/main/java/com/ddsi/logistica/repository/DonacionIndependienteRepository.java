package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;

import java.util.UUID;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DonacionIndependienteRepository extends MongoRepository<DonacionIndependiente, UUID>  {
}
