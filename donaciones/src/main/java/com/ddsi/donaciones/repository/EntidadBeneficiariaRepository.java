package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, UUID> {

    List<EntidadBeneficiaria> findByActivo(Boolean activo);
    // Optional<EntidadBeneficiaria> findByIdAndActivoTrue(UUID uuid);
    boolean existsByTelefonoAndActivoTrue(String telefono);

    boolean existsByTelefono(String telefono);
    Optional<EntidadBeneficiaria> findByTelefonoAndActivoFalse(String telefono);
}
