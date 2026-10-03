package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Categoria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByNombre(String nombre);

    void deleteByNombre(String nombre);
}
