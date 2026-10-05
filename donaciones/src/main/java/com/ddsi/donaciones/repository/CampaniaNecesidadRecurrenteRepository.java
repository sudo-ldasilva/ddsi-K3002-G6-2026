package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadRecurrente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CampaniaNecesidadRecurrenteRepository extends JpaRepository<CampaniaNecesidadRecurrente, UUID> {
}
