package com.ddsi.logistica.service;

import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.errors.*;

import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class GestorCamion {
    private CamionRepository camionRepository;

    public GestorCamion(CamionRepository camionRepository, Mapper mapper) {
        this.camionRepository = camionRepository;
    }

    public CamionDTO toDTO(Camion camion) {
        return new CamionDTO(
            camion.getPatente(),
            camion.getCapacidadVolumen(),
            camion.getCapacidadCarga(),
            camion.getAltura(),
            camion.getDisponible()
        );
    }

    public List<CamionDTO> getCamiones() {
        return camionRepository.findAll()
                               .stream()
                               .map(c -> this.toDTO(c))
                               .toList();
    }

    public CamionDTO agregarCamion(CamionDTO camion) {
        Camion guardado = camionRepository.findById(camion.getPatente()).orElse(null);
        if (guardado != null && guardado.getActivo()) throw new CamionYaExistenteException();
        return this.toDTO(camionRepository.save(new Camion(
            camion.getPatente(),
            camion.getCapacidadVolumen(),
            camion.getCapacidadCarga(),
            camion.getAltura(),
            camion.getDisponible()
        )));
    }

    public CamionDTO buscarCamion(String patente)  {
        return this.toDTO(camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new));
    }

    public CamionDTO actualizarCamion(String patente, CamionDTO camionNuevo) {
        Camion camion = camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new);

        camion.setCapacidadVolumen(camionNuevo.getCapacidadVolumen());
        camion.setCapacidadCarga(camionNuevo.getCapacidadCarga());
        camion.setAltura(camionNuevo.getAltura());
        camion.setDisponible(camionNuevo.getDisponible());

        return this.toDTO(camionRepository.save(camion));
    }

    public CamionDTO eliminarCamion(String patente) {
        Camion camion = camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new);
        camion.setActivo(false);
        return this.toDTO(camionRepository.save(camion));
    }

    public List<Camion> getCamionesDisponibles() {
        return camionRepository.findByDisponibleTrueAndActivoTrue();
    }

    public List<Camion> getCamionesActivos() {
        return camionRepository.findByActivoFalse();
    }

    public boolean entraEnAlgunCamion(double peso, double volumen) {
        return camionRepository.existsByActivoTrueAndCapacidadCargaGreaterThanEqualAndCapacidadVolumenGreaterThanEqual(peso, volumen);
    }
}
