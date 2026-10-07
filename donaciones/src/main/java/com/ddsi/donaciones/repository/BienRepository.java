package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Bien;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BienRepository extends JpaRepository<Bien, Long> {
    Optional<Bien> findByDescripcionAndTipoBien(String descripcion, String tipoBien);
}
