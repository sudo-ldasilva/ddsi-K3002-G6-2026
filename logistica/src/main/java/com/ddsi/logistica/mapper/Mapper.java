package com.ddsi.logistica.mapper;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.dto.*;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.repository.DireccionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class Mapper {

    @Autowired
    DireccionRepository direccionRepository;

    public Mapper() {
    }

    // Parada
    public ParadaDTO toDTO(Parada p, UUID rutaUuid) {
        if(p == null) return null;
        ParadaDTO dto = new ParadaDTO(
                p.getUuid(),
                p.getEntregas().stream().map(e -> e.getUuid()).collect(Collectors.toCollection(ArrayList::new)),
                p.getDireccion().getUuid(),
                rutaUuid
        );
        dto.setVisitada(p.isVisitada());
        dto.setFechaVisita(p.getFechaVisita());
        return dto;
    }

    // Ruta
    public RutaDTO toDTO(Ruta r) {
        RutaDTO dto = new RutaDTO(
                r.getUuid(),
                r.getParadas().stream()
                        .map(p -> this.toDTO(p, r.getUuid()))
                        .collect(Collectors.toCollection(ArrayList::new)),
                r.getCamion(),
                r.getFecha()
        );
        Parada siguiente = r.siguienteParada();
        Parada ultima = r.ultimaParadaVisitada();
        dto.setIniciada(r.iniciada());
        dto.setFinalizada(r.finalizada());
        dto.setSiguienteParada(siguiente == null ? null : siguiente.getUuid());
        dto.setUltimaParadaVisitada(ultima == null ? null : ultima.getUuid());
        dto.setCamionDisponibleAlFinalizar(r.getCamionDisponibleAlFinalizar());
        return dto;
    }

    // Entrega
    public EntregaDTO toDTO(Entrega e) {
        EntregaDTO dto = new EntregaDTO(
                e.getUuid(),
                e.getDonaciones(),
                e.getRazonSocial(),
                e.getUuidEntidad(),
                e.getUuidDonante(),
                e.getDireccionEntidad().getUuid(),
                e.getDireccionDeposito().getUuid(),
                e.getPeso(),
                e.getVolumen(),
                e.getEstado(),
                e.getRuta() == null ? null : this.toDTO(e.getParada(), e.getRuta().getUuid())
        );
        dto.setFechaLimiteConfirmacion(e.fechaLimiteConfirmacion());
        return dto;
    }

    // DonacionIndependiente
    public DonacionIndependienteDTO toDTO(DonacionIndependiente e) {
        return new DonacionIndependienteDTO(
                e.getUuid(),
                e.getPeso(),
                e.getVolumen(),
                e.getUuidEntidad(),
                e.getUuidDonante(),
                e.getRazonSocial(),
                e.getDireccionEntidad(),
                e.getDireccionDeposito()
        );
    }

    // Camion
    public CamionDTO toDTO(Camion camion) {
        return new CamionDTO(
                camion.getPatente(),
                camion.getCapacidadVolumen(),
                camion.getCapacidadCarga(),
                camion.getAltura(),
                camion.getDisponible()
        );
    }

}
