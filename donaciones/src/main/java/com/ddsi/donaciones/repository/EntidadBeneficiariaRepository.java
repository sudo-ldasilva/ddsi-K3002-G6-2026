package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

@Transactional
public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, UUID> {

    Optional<EntidadBeneficiaria> findByTelefono(String telefono);

    boolean existsByTelefono(String telefono);

    void deleteByTelefono(String telefono);
}
