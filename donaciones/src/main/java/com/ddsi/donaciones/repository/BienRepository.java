package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Bien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BienRepository extends JpaRepository<Bien, Long> {
    @Query("""
        SELECT b
        FROM Bien b
        WHERE b.descripcion = :descripcion
            AND TYPE(b) = Bien
    """)
    Optional<Bien> findBienNormalByDescripcion(String descripcion);
}
