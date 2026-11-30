package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Donacion;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Locacion.Direccion;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}
