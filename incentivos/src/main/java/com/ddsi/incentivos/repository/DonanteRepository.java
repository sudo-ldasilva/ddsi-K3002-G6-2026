package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Donante.Donante;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonanteRepository extends JpaRepository<Donante, UUID> {

    @Query("""
    SELECT d
    FROM Donante d
    WHERE (
        SELECT COUNT(i)
        FROM Insignia i
        WHERE i MEMBER OF d.insignias
          AND i.fechaCompletada >= :inicioMes
          AND i.fechaCompletada < :inicioMesSiguiente
    ) > 0 AND d.activo=true
    ORDER BY (
        SELECT COUNT(i)
        FROM Insignia i
        WHERE i MEMBER OF d.insignias
          AND i.fechaCompletada >= :inicioMes
          AND i.fechaCompletada < :inicioMesSiguiente
    ) DESC
    """)
    List<Donante> obtenerRankingDonantesMes(@Param("inicioMes")LocalDate inicioMes, @Param("inicioMesSiguiente")LocalDate inicioMesSiguiente);

    List<Donante> findByActivo(Boolean activo);
}
