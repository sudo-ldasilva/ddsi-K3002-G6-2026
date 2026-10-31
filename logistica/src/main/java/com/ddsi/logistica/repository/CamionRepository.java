package com.ddsi.logistica.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ddsi.logistica.domain.Camion.Camion;

public interface CamionRepository extends MongoRepository<Camion, String>  {
    List<Camion> findByDisponibleTrueAndActivoTrue();
    boolean existsByDisponibleTrueAndActivoTrueAndCapacidadCargaGreaterThanEqualAndCapacidadVolumenGreaterThanEqual(
        double peso,
        double volumen
    );
    List<Camion> findByActivoFalse();
}
