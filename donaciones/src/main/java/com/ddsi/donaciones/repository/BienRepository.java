package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Bien;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BienRepository extends JpaRepository<Bien, Long> {
    List<Bien> findByActivoAndSubcategoria_Id(Boolean activo ,Long subcategoria);
    boolean existsByDescripcionAndActivoTrue(String descripcion);

    List<Bien> findByActivo(boolean activo);
    // Optional<Bien> findByIdAndActivoTrue(Long id);
}
