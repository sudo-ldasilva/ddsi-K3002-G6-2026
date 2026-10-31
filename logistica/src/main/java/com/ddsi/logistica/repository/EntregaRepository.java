package com.ddsi.logistica.repository;

import java.util.ArrayList;
import java.util.UUID;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;

public interface EntregaRepository extends MongoRepository<Entrega, UUID> {
    public ArrayList<Entrega> findAllByEstado(Estado estado);
}
