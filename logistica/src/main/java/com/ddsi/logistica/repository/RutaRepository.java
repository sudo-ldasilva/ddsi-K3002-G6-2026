package com.ddsi.logistica.repository;

import java.util.UUID;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ddsi.logistica.domain.Rutas.Ruta;

public interface RutaRepository extends MongoRepository<Ruta, UUID>  {

    public List<Ruta> findByFecha(LocalDate fecha);
}
