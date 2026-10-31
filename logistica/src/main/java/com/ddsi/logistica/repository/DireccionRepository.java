package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Entregas.Direccion;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DireccionRepository extends MongoRepository<Direccion, UUID> {
    Optional<Direccion> findByDireccionAndCiudadAndPais(
        String direccion,
        String ciudad,
        String pais
    );
}
