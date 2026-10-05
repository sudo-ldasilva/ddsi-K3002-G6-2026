package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Entregas.Direccion;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DireccionRepository extends JpaRepository<Direccion, Long>  {
}
