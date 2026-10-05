package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donante.Donante;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

@Transactional
public interface DonanteRepository extends JpaRepository<Donante, UUID> {

    Optional<Donante> findByMail(String mail);

    void deleteByMail(String mail);

    boolean existsByMail(String mail);
}
