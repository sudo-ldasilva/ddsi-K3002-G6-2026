package com.ddsi.logistica.service;

import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.errors.*;
import com.ddsi.logistica.mapper.Mapper;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class GestorEntrega {

    private GestorRuta gestorRuta;
    private NotificacionesRepository notificacionesRepository;
    private EntregaRepository entregaRepository;
    private Mapper mapper;

    public GestorEntrega(@Lazy GestorRuta gestorRuta, EntregaRepository entregaRepository, NotificacionesRepository notificacionesRepository, Mapper mapper) {
        this.gestorRuta = gestorRuta;
        this.notificacionesRepository = notificacionesRepository;
        this.entregaRepository = entregaRepository;
        this.mapper = mapper;
    }

    public void actualizarEntrega(Entrega entrega) {
        entregaRepository.save(entrega);
    }

    public EntregaDTO buscarEntrega(UUID uuid) {
        return mapper.toDTO(entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new));
    }

    /**
     * Búsqueda con filtros dinámicos (los que vienen en null no se aplican).
     * - estado: coincidencia exacta.
     * - razonSocial: contiene el texto, sin distinguir mayúsculas.
     * - patente: patente del camión de la ruta a la que pertenece la entrega.
     */
    public List<EntregaDTO> buscarEntregas(Estado estado, String razonSocial, String patente) {
        List<Entrega> base = (estado != null) ? entregaRepository.findByEstado(estado) : entregaRepository.findAll();

        return base.stream()
                   .filter(e -> razonSocial == null || razonSocial.isBlank()
                           || (e.getRazonSocial() != null
                               && e.getRazonSocial().toLowerCase().contains(razonSocial.trim().toLowerCase())))
                   .filter(e -> patente == null || patente.isBlank()
                           || (e.getParada() != null
                               && e.getParada().getRuta() != null
                               && e.getParada().getRuta().getCamion() != null
                               && patente.trim().equalsIgnoreCase(e.getParada().getRuta().getCamion().getPatente())))
                   .map(e -> mapper.toDTO(e))
                   .toList();
    }

    public List<Entrega> obtenerEntregasPendientes() {
        return entregaRepository.findAllByEstadoAndParadaIsNull(Estado.PENDIENTE);
    }

    public EntregaDTO agregarConfirmacionEntrega(UUID uuid, String foto) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        entrega.setFotoConfirmacion(foto);
        return mapper.toDTO(entregaRepository.save(entrega));
    }

    public EntregaDTO registrarEntregaExitosa(UUID uuid) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        if (entrega.getEstado() != Estado.EN_TRASLADO) throw new TransicionDeEstadoDeEntregaNoValidoException();
        entrega.setEstadoEntrega(Estado.ENTREGADA);
        entrega = entregaRepository.save(entrega);

        Notificacion notificacion = new Notificacion(
            TipoNotificacion.ENTREGA_EXITOSA,

            entrega.getDonaciones().stream().map(DonacionIndependiente::getUUID).collect(Collectors.toCollection(ArrayList::new)),

            new ArrayList<>(List.of(entrega.getRazonSocial())),

            gestorRuta.getMapa(entrega.getParada().getRuta().getUUID()),

            gestorRuta.buscarRuta(entrega.getParada().getRuta().getUUID()).getCamion().getPatente(),

            LocalDateTime.now(),

            null
        );
        notificacionesRepository.save(notificacion);

        return mapper.toDTO(entrega);
    }

    public EntregaDTO registrarEntregaFallida(UUID uuid, String justificacion) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        if (entrega.getEstado() != Estado.EN_TRASLADO) throw new TransicionDeEstadoDeEntregaNoValidoException();
        entrega.setEstadoEntrega(Estado.NO_RECIBIDA);
        entrega = entregaRepository.save(entrega);

        Notificacion notificacion = new Notificacion(
            TipoNotificacion.ENTREGA_FALLIDA,

            entrega.getDonaciones().stream().map(DonacionIndependiente::getUUID).collect(Collectors.toCollection(ArrayList::new)),

            new ArrayList<>(List.of(entrega.getRazonSocial())),

            gestorRuta.getMapa(entrega.getParada().getRuta().getUUID()),

            gestorRuta.buscarRuta(entrega.getParada().getRuta().getUUID()).getCamion().getPatente(),

            LocalDateTime.now(),

            justificacion
        );

        notificacionesRepository.save(notificacion);
        return mapper.toDTO(entrega);
    }
}
