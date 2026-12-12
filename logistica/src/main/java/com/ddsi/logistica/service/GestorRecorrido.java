package com.ddsi.logistica.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.errors.*;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.CamionRepository;
import com.ddsi.logistica.repository.ParadaRepository;
import com.ddsi.logistica.repository.RutaRepository;

@Service
public class GestorRecorrido {

    private final RutaRepository rutaRepository;
    private final ParadaRepository paradaRepository;
    private final CamionRepository camionRepository;
    private final Mapper mapper;

    public GestorRecorrido(RutaRepository rutaRepository, ParadaRepository paradaRepository,
                           CamionRepository camionRepository, Mapper mapper) {
        this.rutaRepository = rutaRepository;
        this.paradaRepository = paradaRepository;
        this.camionRepository = camionRepository;
        this.mapper = mapper;
    }

    private Ruta buscarRuta(UUID uuid) {
        return rutaRepository.findById(uuid).orElseThrow(RutaNotFoundException::new);
    }

    public RutaDTO registrarVisitaParada(UUID rutaUuid, UUID paradaUuid) {
        Ruta ruta = this.buscarRuta(rutaUuid);
        if (!ruta.iniciada()) throw new RutaNoIniciadaException();

        Parada siguiente = ruta.siguienteParada();
        if (siguiente == null || !siguiente.getUuid().equals(paradaUuid)) throw new ParadaFueraDeOrdenException();

        siguiente.registrarVisita(LocalDateTime.now());
        paradaRepository.save(siguiente);
        rutaRepository.save(ruta);
        return mapper.toDTO(ruta);
    }

    public String getMapaSiguienteTramo(UUID rutaUuid) {
        return this.buscarRuta(rutaUuid).crearMapaSiguienteTramo();
    }

    public RutaDTO informarDisponibilidadCamion(UUID rutaUuid, boolean disponible) {
        Ruta ruta = this.buscarRuta(rutaUuid);
        if (!ruta.finalizada()) throw new RutaNoFinalizadaException();
        if (ruta.disponibilidadInformada()) throw new DisponibilidadYaInformadaException();

        Camion camion = camionRepository.findById(ruta.getCamion().getPatente()).orElseThrow(CamionNotFoundException::new);
        camion.setDisponible(disponible);
        camionRepository.save(camion);

        ruta.informarDisponibilidadCamion(disponible);
        rutaRepository.save(ruta);
        return mapper.toDTO(ruta);
    }
}
