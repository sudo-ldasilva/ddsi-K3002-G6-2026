package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Donacion;

import com.ddsi.donaciones.domain.Donante.Donante;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

@Transactional
public interface DonacionRepository extends JpaRepository<Donacion, UUID> {
    List<Donacion> findByDonante(Donante donante);

    List<Donacion> findByFueSegmentada(Boolean fueSegmentada);
}
