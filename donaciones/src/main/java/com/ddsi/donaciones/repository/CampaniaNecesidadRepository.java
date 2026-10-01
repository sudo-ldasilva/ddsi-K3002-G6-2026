package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

@Repository
public interface CampaniaNecesidadRepository extends JpaRepository<CampaniaNecesidad, UUID> {
}
