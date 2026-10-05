package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DonacionIndependienteRepository extends JpaRepository<DonacionIndependiente, UUID>  {
}
