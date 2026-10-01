package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, String> {
}
