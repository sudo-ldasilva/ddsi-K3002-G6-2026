package com.ddsi.logistica.repository;

import java.util.ArrayList;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;

public interface EntregaRepository extends JpaRepository<Entrega, UUID> {
    public ArrayList<Entrega> findAllByEstado(Estado estado);
}
