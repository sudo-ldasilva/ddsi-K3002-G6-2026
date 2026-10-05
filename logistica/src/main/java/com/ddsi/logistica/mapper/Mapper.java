package com.ddsi.logistica.mapper;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.dto.*;
import com.ddsi.logistica.repository.DireccionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class Mapper {

    @Autowired
    DireccionRepository direccionRepository;

    public Mapper() {
    }

    // Parada
    public ParadaDTO toDTO(Parada p) {
        if(p == null) return null;
        return new ParadaDTO(
            p.getUUID(),
            p.getNroOrden(),
            p.getEntregas().stream().map(e -> e.getUUID()).collect(Collectors.toCollection(ArrayList::new)),
            this.toDTO(p.getDireccion()),
            p.getVisitada(),
            p.getRuta().getUUID()
        );
    }

    // public Parada toEntity(ParadaDTO dto) {
    //     if(dto == null) return null;
    //     return new Parada();
    // }

    // Ruta
    public RutaDTO toDTO(Ruta r) {
        return new RutaDTO(
            r.getUUID(),
            r.getParadas().stream()
                          .map(p -> this.toDTO(p))
                          .collect(Collectors.toCollection(ArrayList::new)),
            r.getCamion()
        );
    }

    // public Ruta toEntity(RutaDTO dto) {
    //     if(dto == null) return null;
    //     return new Ruta();
    // }

    // Entrega
    public EntregaDTO toDTO(Entrega e) {
        return new EntregaDTO(
            e.getDonaciones(),
            e.getRazonSocial(),
            this.toDTO(e.getDireccionEntidad()),
            this.toDTO(e.getDireccionDeposito()),
            e.getPeso(),
            e.getVolumen(),
            e.getEstado(),
            this.toDTO(e.getParada())
        );
    }

    // public Entrega toEntity(EntregaDTO dto) {
    //     if(dto == null) return null;
    //     return new Entrega();
    // }

    // DonacionIndependiente
    public DonacionIndependienteDTO toDTO(DonacionIndependiente e) {
        return new DonacionIndependienteDTO(
            e.getUUID(),
            e.getPeso(),
            e.getVolumen(),
            e.getUuidEntidad(),
            e.getRazonSocial(),
            this.toDTO(e.getDireccionEntidad()),
            this.toDTO(e.getDireccionDeposito())
        );
    }

    public DonacionIndependiente toEntity(DonacionIndependienteDTO dto) {
        if(dto == null) return null;
        return new DonacionIndependiente(
            dto.getPeso(),
            dto.getVolumen(),
            dto.getUuidEntidad(),
            dto.getRazonSocial(),
            this.toEntity(dto.getDireccionEntidad()),
            this.toEntity(dto.getDireccionDeposito())
        );
    }

    // Direccion
    public DireccionDTO toDTO(Direccion e) {
        return new DireccionDTO(
            e.getDireccion(),
            e.getCiudad(),
            e.getPais()
        );
    }

    public Direccion toEntity(DireccionDTO dto) {
        if(dto == null) return null;

        return direccionRepository
            .findByDireccionAndCiudadAndPais(
                dto.getDireccion(),
                dto.getCiudad(),
                dto.getPais()
            )
            .orElseGet(() -> direccionRepository.save(new Direccion(
                dto.getDireccion(),
                dto.getCiudad(),
                dto.getPais()
            )));
    }

}
