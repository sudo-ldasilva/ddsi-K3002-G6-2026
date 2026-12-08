package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Donacion;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Locacion.Direccion;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Transactional
public interface DonacionRepository extends JpaRepository<Donacion, UUID> {
    List<Donacion> findByDonante(Donante donante);

    List<Donacion> findByFueSegmentada(Boolean fueSegmentada);

    @Query("""
        SELECT DISTINCT d.direccionDeposito
        FROM Donacion d
        WHERE d.direccionDeposito IS NOT NULL
    """)
    List<Direccion> findDepositos();

    @Query("""
        SELECT DISTINCT d
        FROM Donacion d
        JOIN d.bienes bd
        WHERE d.fecha >= :desde
          AND bd.foto IS NOT NULL
          AND TRIM(bd.foto) <> ''
        ORDER BY d.fecha DESC
    """)
    List<Donacion> findConImagenesDesde(@Param("desde") LocalDate desde);
}
