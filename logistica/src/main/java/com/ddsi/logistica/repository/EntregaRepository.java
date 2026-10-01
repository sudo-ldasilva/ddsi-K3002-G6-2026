package com.ddsi.logistica.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ddsi.logistica.domain.Entregas.Entrega;

public interface EntregaRepository extends JpaRepository<Entrega, UUID> {
}
