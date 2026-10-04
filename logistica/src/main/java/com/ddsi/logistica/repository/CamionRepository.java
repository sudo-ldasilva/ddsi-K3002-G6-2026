package com.ddsi.logistica.repository;

import com.ddsi.logistica.domain.Camion.Camion;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CamionRepository extends JpaRepository<Camion, String>  {
}
