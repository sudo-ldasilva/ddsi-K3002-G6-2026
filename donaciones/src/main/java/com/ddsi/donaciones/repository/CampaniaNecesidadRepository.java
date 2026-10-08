package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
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
    WHERE cn.activo = true AND ni.subcategoria = :donacionIndependiente.subcategoria
    ORDER BY cn.fechaInicio DESC
    """)
    List<CampaniaNecesidad> buscarCampaniasCompatibilidadSemantica(@Param("donacion") DonacionIndependiente donacionIndependiente, Pageable pageable);

    @Query("""
    SELECT DISTINCT cn
    FROM CampaniaNecesidad cn
    JOIN cn.entidadBeneficiaria eb
    JOIN cn.necesidades ni
    WHERE cn.activo = true AND ni.subcategoria = :donacionIndependiente.subcategoria
    ORDER BY eb.cantidadDeDonacionesDelCuatrimestre ASC
    """)
    List<CampaniaNecesidad> buscarCampaniasPrioridadSubatendidos(@Param("donacion") DonacionIndependiente donacionIndependiente, Pageable pageable);
}
