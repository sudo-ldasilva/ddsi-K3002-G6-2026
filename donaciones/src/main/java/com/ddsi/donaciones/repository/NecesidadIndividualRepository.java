package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NecesidadIndividualRepository extends JpaRepository<NecesidadIndividual, UUID> {
}
