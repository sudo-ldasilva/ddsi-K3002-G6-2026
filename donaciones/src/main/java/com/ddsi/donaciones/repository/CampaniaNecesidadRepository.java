package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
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
    ORDER BY cn.fechaInicio DESC
    """)
    List<CampaniaNecesidad> buscarCampaniasCompatibilidadSemantica(@Param("subcategoria")Subcategoria subcategoria, Pageable pageable);

    @Query("""
    SELECT cn
    FROM CampaniaNecesidad cn
    JOIN cn.entidadBeneficiaria eb
    JOIN cn.necesidades ni
    WHERE cn.activo = true AND ni.subcategoria = :subcategoria
    GROUP BY cn, eb.cantidadDeDonacionesDelCuatrimestre
    ORDER BY eb.cantidadDeDonacionesDelCuatrimestre ASC
    """)
    List<CampaniaNecesidad> buscarCampaniasPrioridadSubatendidos(@Param("subcategoria") Subcategoria subcategoria, Pageable pageable);
}
