package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubcategoriaRepository extends JpaRepository<Subcategoria,Long> {

    boolean existsByNombre(String nombre);
}
