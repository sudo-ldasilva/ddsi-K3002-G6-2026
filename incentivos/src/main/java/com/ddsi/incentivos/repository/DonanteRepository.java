package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Donante.Donante;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DonanteRepository extends JpaRepository<Donante, UUID> {
}
