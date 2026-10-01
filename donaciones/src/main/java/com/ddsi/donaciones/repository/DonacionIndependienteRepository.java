package com.ddsi.donaciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import java.util.UUID;

public interface DonacionIndependienteRepository extends JpaRepository<DonacionIndependiente, UUID> {
}
