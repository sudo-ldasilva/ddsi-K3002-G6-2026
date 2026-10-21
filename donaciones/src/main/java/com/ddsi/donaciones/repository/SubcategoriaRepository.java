package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubcategoriaRepository extends JpaRepository<Subcategoria,Long> {
    Optional<Subcategoria> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    List<Subcategoria>  findByActivoAndCategoria_Id(Boolean activo,Long categoriaId);
}
