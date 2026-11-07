package com.ddsi.logistica.service;

import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.errors.*;

import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class GestorCamion {
    private CamionRepository camionRepository;

    public GestorCamion(CamionRepository camionRepository, Mapper mapper) {
        this.camionRepository = camionRepository;
    }

    public ArrayList<Camion> getCamiones() {
        return new ArrayList<>(camionRepository.findAll());
    }

    public void agregarCamion(Camion camion) {
        Camion guardado = camionRepository.findById(camion.getPatente()).orElse(null);
        if(guardado != null && guardado.getActivo()) throw new CamionYaExistenteException();
        camionRepository.save(camion);
    }

    public Camion buscarCamion(String patente)  {
        return camionRepository.findById(patente).orElseThrow(CamionNotFoundException::new);
    }

    public Camion actualizarCamion(String patente, Camion camionNuevo) {
        Camion camion = this.buscarCamion(patente);

        camion.setCapacidadVolumen(camionNuevo.getCapacidadVolumen());
        camion.setCapacidadCarga(camionNuevo.getCapacidadCarga());
        camion.setAltura(camionNuevo.getAltura());
        camion.setDisponible(camionNuevo.getDisponible());

        return camionRepository.save(camion);
    }

    public Camion eliminarCamion(String patente) {
        Camion camion = this.buscarCamion(patente);
        camion.setActivo(false);
        return camionRepository.save(camion);
    }

    public List<Camion> getCamionesDisponibles() {
        return camionRepository.findByDisponibleTrueAndActivoTrue();
    }

    public List<Camion> getCamionesActivos() {
        return camionRepository.findByActivoFalse();
    }

    public boolean entraEnAlgunCamion(double peso, double volumen) {
        return camionRepository.existsByDisponibleTrueAndActivoTrueAndCapacidadCargaGreaterThanEqualAndCapacidadVolumenGreaterThanEqual(peso, volumen);
    }
}
