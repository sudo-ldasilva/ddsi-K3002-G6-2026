package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CampaniaNecesidadRepository extends JpaRepository<CampaniaNecesidad, UUID> {
    @Query("""
    SELECT DISTINCT cn
    FROM CampaniaNecesidad cn
    JOIN cn.necesidades ni
    WHERE cn.activo = true AND ni.subcategoria = :subcategoria
        AND ni.cantidadNecesaria > (
            SELECT COALESCE(SUM(b.cantidad), 0)
            FROM DonacionIndependiente di
            JOIN di.bienes b
            WHERE di.necesidad = ni
        )
    ORDER BY cn.fechaInicio ASC, cn.uuid
    """)
    List<CampaniaNecesidad> buscarCampaniasCompatibilidadSemantica(@Param("subcategoria")Subcategoria subcategoria, Pageable pageable);

    @Query("""
    SELECT cn
    FROM CampaniaNecesidad cn
    JOIN cn.entidadBeneficiaria eb
    JOIN cn.necesidades ni
    WHERE cn.activo = true AND ni.subcategoria = :subcategoria
        AND ni.cantidadNecesaria > (
            SELECT COALESCE(SUM(b.cantidad), 0)
            FROM DonacionIndependiente di
            JOIN di.bienes b
            WHERE di.necesidad = ni
        )
    GROUP BY cn, eb.cantidadDeDonacionesDelCuatrimestre
    ORDER BY eb.cantidadDeDonacionesDelCuatrimestre ASC
    """)
    List<CampaniaNecesidad> buscarCampaniasPrioridadSubatendidos(@Param("subcategoria") Subcategoria subcategoria, Pageable pageable);
}
