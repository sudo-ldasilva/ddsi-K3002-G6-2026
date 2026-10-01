package com.ddsi.logistica.repository;

import java.util.UUID;

import com.ddsi.logistica.domain.Rutas.Ruta;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RutaRepository extends JpaRepository<Ruta, UUID>  {
}
