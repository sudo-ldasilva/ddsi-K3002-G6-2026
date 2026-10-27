package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Categoria;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Transactional
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Boolean existsByNombre(String nombre);

    List<Categoria> findByActivo(Boolean activo);
}
