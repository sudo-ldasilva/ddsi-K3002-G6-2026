package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CampaniaNecesidadRepository extends JpaRepository<CampaniaNecesidad, UUID> {
}
