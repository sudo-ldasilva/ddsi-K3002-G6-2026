package com.ddsi.logistica.service;

import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.errors.*;

import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class GestorDireccion {

    private DireccionRepository direccionRepository;

    public GestorDireccion(DireccionRepository direccionRepository) {
        this.direccionRepository = direccionRepository;
    }

    public Direccion getDireccion(UUID uuid) {
        return direccionRepository.findById(uuid).orElseThrow(DireccionNotFoundException::new);
    }

    public Direccion agregarDireccion(Direccion direccion) {
        GeolocalizadorService geolocalizador = new GeolocalizadorService();
        geolocalizador.geolocalizarDireccion(direccion);
        return direccionRepository.save(direccion);
    }

    public Direccion eliminarDireccion(UUID uuid) {
        Direccion direccion = direccionRepository.findById(uuid).orElseThrow(DireccionNotFoundException::new);
        direccionRepository.deleteById(uuid);
        return direccion;
    }
}
