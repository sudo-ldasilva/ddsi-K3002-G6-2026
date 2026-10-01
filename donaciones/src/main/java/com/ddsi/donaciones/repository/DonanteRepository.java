package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donante.Donante;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DonanteRepository extends JpaRepository<Donante, String> {
}
