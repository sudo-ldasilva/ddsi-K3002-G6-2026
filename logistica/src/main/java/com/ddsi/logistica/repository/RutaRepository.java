package com.ddsi.logistica.repository;

import java.util.UUID;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.ddsi.logistica.domain.Rutas.Ruta;

public interface RutaRepository extends MongoRepository<Ruta, UUID>  {
    List<Ruta> findByFecha(LocalDate fecha);

    @Query("{ 'paradas.entregas.$id': { $in: ?0 } }")
    List<Ruta> findByEntregaIds(Collection<UUID> entregaIds);

}
