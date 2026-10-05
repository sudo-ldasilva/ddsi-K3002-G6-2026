package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Locacion.Pais;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaisRepository extends JpaRepository<Pais, Integer> {
}
