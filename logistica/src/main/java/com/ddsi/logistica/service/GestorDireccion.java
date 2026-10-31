package com.ddsi.logistica.service;

import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.dto.DireccionDTO;

import org.springframework.stereotype.Service;

@Service
public class GestorDireccion {

    private DireccionRepository direccionRepository;

    public GestorDireccion(DireccionRepository direccionRepository) {
        this.direccionRepository = direccionRepository;
    }

    public Direccion getDireccion(DireccionDTO dto) {
        return direccionRepository.findById(dto.getUuid()).orElseGet(() -> {
            Direccion d = new Direccion(
                dto.getUuid(),
                dto.getDireccion(),
                dto.getCiudad(),
                dto.getPais()
            );
            GeolocalizadorService geolocalizador = new GeolocalizadorService();
            geolocalizador.geolocalizarDireccion(d);
            return direccionRepository.save(d);
        });
    }
}
