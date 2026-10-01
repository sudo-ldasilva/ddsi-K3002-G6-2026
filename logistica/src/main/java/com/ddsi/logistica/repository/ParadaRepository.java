package com.ddsi.logistica.repository;

import java.util.UUID;

import com.ddsi.logistica.domain.Rutas.Parada;

import org.springframework.data.jpa.repository.JpaRepository;


public interface ParadaRepository extends JpaRepository<Parada, UUID>  {
}
