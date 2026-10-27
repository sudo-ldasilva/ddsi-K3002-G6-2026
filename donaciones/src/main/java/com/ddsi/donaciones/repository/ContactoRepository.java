package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {
}
