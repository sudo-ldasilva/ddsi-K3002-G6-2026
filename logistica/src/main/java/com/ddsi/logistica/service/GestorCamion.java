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
    private Mapper mapper;

    public GestorCamion(CamionRepository camionRepository, Mapper mapper) {
        this.camionRepository = camionRepository;
        this.mapper = mapper;
    }

    public List<CamionDTO> getCamiones() {
        return camionRepository.findAll()
                               .stream()
                               .map(c -> mapper.toDTO(c))
                               .toList();
    }

    public CamionDTO agregarCamion(CamionDTO camion) {
        Camion guardado = camionRepository.findById(camion.getPatente()).orElse(null);
        if (guardado != null && guardado.getActivo()) throw new CamionYaExistenteException();
        return mapper.toDTO(camionRepository.save(new Camion(
            camion.getPatente(),
            camion.getCapacidadVolumen(),
            camion.getCapacidadCarga(),
            camion.getAltura(),
            camion.getDisponible()
        )));
    }

    public CamionDTO buscarCamion(String patente)  {
        return mapper.toDTO(camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new));
    }

    public CamionDTO actualizarCamion(String patente, CamionDTO camionNuevo) {
        Camion camion = camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new);

        camion.setCapacidadVolumen(camionNuevo.getCapacidadVolumen());
        camion.setCapacidadCarga(camionNuevo.getCapacidadCarga());
        camion.setAltura(camionNuevo.getAltura());
        camion.setDisponible(camionNuevo.getDisponible());

        return mapper.toDTO(camionRepository.save(camion));
    }

    public CamionDTO eliminarCamion(String patente) {
        Camion camion = camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new);
        camion.setActivo(false);
        return mapper.toDTO(camionRepository.save(camion));
    }

    public List<Camion> getCamionesDisponibles() {
        return camionRepository.findByDisponibleTrueAndActivoTrue();
    }

    public List<Camion> getCamionesActivos() {
        return camionRepository.findByActivoTrue();
    }

    public boolean entraEnAlgunCamion(double peso, double volumen) {
        return camionRepository.existsByActivoTrueAndCapacidadCargaGreaterThanEqualAndCapacidadVolumenGreaterThanEqual(peso, volumen);
    }
}
