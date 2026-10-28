package com.ddsi.incentivos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ddsi.incentivos.domain.Donante.Contacto;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {
}
