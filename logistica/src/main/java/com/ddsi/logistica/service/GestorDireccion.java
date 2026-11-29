package com.ddsi.logistica.service;

import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.errors.DireccionNotFoundException;

import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class GestorDireccion {

    private DireccionRepository direccionRepository;

    public GestorDireccion(DireccionRepository direccionRepository) {
        this.direccionRepository = direccionRepository;
    }

    public Direccion getDireccion(Direccion direccion) {
        return direccionRepository.findById(direccion.getUuid()).orElse(direccionRepository.save(direccion));
    }

    public Direccion buscarDireccion(UUID uuid) {
        return direccionRepository.findById(uuid).orElseThrow(DireccionNotFoundException::new);
    }
}
