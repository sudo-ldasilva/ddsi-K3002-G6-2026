package com.ddsi.donaciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface DonacionIndependienteRepository extends JpaRepository<DonacionIndependiente, UUID> {
    @Query("""
        SELECT DISTINCT di
        FROM DonacionIndependiente di
        JOIN di.historialEstados e
        JOIN di.bienes bd
        WHERE bd.bien.subcategoria.categoria.esPerecedero = true AND 
            bd.bien.fechaVencimiento > CURRENT_DATE AND
            e.fechaInicio = (SELECT MAX(e2.fechaInicio) FROM EstadoDonacion e2 WHERE e2 MEMBER OF di.historialEstados) AND
            e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.EN_DEPOSITO
                                                                                                                                        
    """)
    List<DonacionIndependiente> findDonacionesIndependientesVencidadEnDeposito();

    @Query("""
        SELECT di
        FROM DonacionIndependiente di
        JOIN di.historialEstados e
        WHERE e.fechaInicio = (SELECT MAX(e2.fechaInicio) FROM EstadoDonacion e2 WHERE e2 MEMBER OF di.historialEstados) AND
            e.estado = com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion.ASIGNACION_REALIZADA
    """)
    List<DonacionIndependiente> findDonacionesAsignadas();
}
