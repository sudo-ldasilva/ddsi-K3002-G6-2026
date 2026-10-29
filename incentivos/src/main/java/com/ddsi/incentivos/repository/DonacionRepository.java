package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface DonacionRepository extends JpaRepository<DonacionIndependiente, UUID> {

    @Query("""
        SELECT DISTINCT YEAR(d.fecha), MONTH(d.fecha)
        FROM DonacionIndependiente d
        WHERE d.donante.id = :donanteId
    """)
    List<Object[]> obtenerMesesConDonaciones(UUID donanteId);
}
