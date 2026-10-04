package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Categoria;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Transactional
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByNombre(String nombre);

    void deleteByNombre(String nombre);
}
