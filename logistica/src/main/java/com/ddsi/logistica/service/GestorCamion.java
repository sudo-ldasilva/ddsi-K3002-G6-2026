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
        return camionRepository.findByActivoTrue()
                               .stream()
                               .map(c -> mapper.toDTO(c))
                               .toList();
    }

    /**
     * Búsqueda con filtros dinámicos. Cada filtro que viene en null simplemente no se aplica.
     * Por defecto no incluye los camiones dados de baja (eliminado lógico).
     */
    public List<CamionDTO> buscarCamiones(Boolean disponible, Double capacidadCargaMinima,
                                          Double capacidadVolumenMinima, Double alturaMaxima,
                                          boolean incluirInactivos) {
        return camionRepository.findAll()
                               .stream()
                               .filter(c -> incluirInactivos || c.getActivo())
                               .filter(c -> disponible == null || c.getDisponible() == disponible)
                               .filter(c -> capacidadCargaMinima == null || c.getCapacidadCarga() >= capacidadCargaMinima)
                               .filter(c -> capacidadVolumenMinima == null || c.getCapacidadVolumen() >= capacidadVolumenMinima)
                               .filter(c -> alturaMaxima == null || c.getAltura() <= alturaMaxima)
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
        if (camionRepository.existsByActivoTrueAndCapacidadCargaGreaterThanEqualAndCapacidadVolumenGreaterThanEqual(peso, volumen)) {
            return true;
        }
        if (!camionRepository.findByActivoTrue().isEmpty()) {
            return false;
        }
        // Sin camiones activos se evalúa contra toda la flota, para no separar las donaciones de a una
        List<Camion> flota = camionRepository.findAll();
        return flota.isEmpty() || flota.stream().anyMatch(c -> c.soportaEntrega(peso, volumen));
    }
}
