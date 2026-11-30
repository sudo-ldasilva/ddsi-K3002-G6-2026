package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Bien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BienRepository extends JpaRepository<Bien, Long> {
    List<Bien> findByActivoAndSubcategoria_Id(Boolean activo ,Long subcategoria);
    boolean existsByDescripcionAndActivoTrue(String descripcion);

    List<Bien> findByActivo(boolean activo);

    @Query("""
        SELECT DISTINCT b
        FROM DonacionIndependiente di
        JOIN di.bienes bd
        JOIN bd.bien b
        JOIN di.historialEstados e
        WHERE (
                e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.EN_DEPOSITO
                OR e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.ASIGNACION_REALIZADA
                OR e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.LISTA_PARA_ENTREGAR
                OR e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.VENCIDA
              )
              AND e.fechaInicio = (
                  SELECT MAX(e2.fechaInicio)
                  FROM DonacionIndependiente di2
                  JOIN di2.historialEstados e2
                  WHERE di2 = di
              )
    """)
    List<Bien> findEnDeposito();
}
