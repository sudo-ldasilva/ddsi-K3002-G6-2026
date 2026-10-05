package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Entregas.Direccion;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DireccionRepository extends JpaRepository<Direccion, Long>  {
    Optional<Direccion> findByDireccionAndCiudadAndPais(
        String direccion,
        String ciudad,
        String pais
    );
}
