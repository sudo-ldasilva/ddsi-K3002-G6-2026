package com.ddsi.donaciones.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface DonacionIndependienteRepository extends JpaRepository<DonacionIndependiente, UUID> {
    @Query("""
        SELECT DISTINCT di
        FROM DonacionIndependiente di
        JOIN di.historialEstados e
        JOIN TREAT(di.bienes AS BienDonadoPerecedero) bd
        WHERE bd.bien.subcategoria.categoria.esPerecedero = true AND
            bd.fechaVencimiento <= CURRENT_DATE AND
            e.fechaInicio = (SELECT MAX(e2.fechaInicio) FROM EstadoDonacion e2 WHERE e2 MEMBER OF di.historialEstados) AND
            e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.EN_DEPOSITO
    """)
    List<DonacionIndependiente> findDonacionesIndependientesVencidadEnDeposito();

    @Query("""
        SELECT di
        FROM DonacionIndependiente di
        JOIN di.historialEstados e
        WHERE e.fechaInicio = (SELECT MAX(e2.fechaInicio) FROM EstadoDonacion e2 WHERE e2 MEMBER OF di.historialEstados) AND
              e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.EN_DEPOSITO
    """)
    List<DonacionIndependiente> findDonacionesEnDeposito();

    @Query("""
        SELECT di
        FROM DonacionIndependiente di
        JOIN di.historialEstados e
        WHERE e.fechaInicio = (SELECT MAX(e2.fechaInicio) FROM EstadoDonacion e2 WHERE e2 MEMBER OF di.historialEstados) AND
            e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.ASIGNACION_REALIZADA
    """)
    List<DonacionIndependiente> findDonacionesEnEstadoAsignada();

    @Query("""
        SELECT di
        FROM DonacionIndependiente di
        WHERE (:asignada = true AND di.necesidad IS NOT NULL)
        OR (:asignada = false AND di.necesidad IS NULL)
    """)
    List<DonacionIndependiente> findByAsignada(@Param("asignada") boolean asignada);

    @Query(
        value = """
            SELECT di
            FROM DonacionIndependiente di
            JOIN di.necesidad n
            JOIN n.campania c
            WHERE c.entidadBeneficiaria.uuid = :entidadId
        """,
        countQuery = """
            SELECT COUNT(di)
            FROM DonacionIndependiente di
            JOIN di.necesidad n
            JOIN n.campania c
            WHERE c.entidadBeneficiaria.uuid = :entidadId
        """
    )
    Page<DonacionIndependiente> findByEntidadBeneficiaria(@Param("entidadId") UUID entidadId, Pageable pageable);

    @Query("""
        SELECT di
        FROM DonacionIndependiente di
        WHERE di.donacion.donante.uuid = :donanteId
          AND (di.subcategoria.id = :subcategoriaId OR :subcategoriaId IS NULL)
          AND (di.subcategoria.categoria.id = :categoriaId OR :categoriaId IS NULL)
          AND (EXISTS (
                SELECT e
                FROM di.historialEstados e
                WHERE e.estado = :estado
                  AND e.fechaInicio = (SELECT MAX(e2.fechaInicio) FROM di.historialEstados e2)
              ) OR :estado IS NULL)
    """)
    Page<DonacionIndependiente> buscarDeDonante(
            @Param("donanteId") UUID donanteId,
            @Param("estado") EstadoDeDonacion estado,
            @Param("categoriaId") Long categoriaId,
            @Param("subcategoriaId") Long subcategoriaId,
            Pageable pageable);
}
