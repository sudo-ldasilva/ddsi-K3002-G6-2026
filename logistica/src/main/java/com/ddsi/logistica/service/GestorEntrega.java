package com.ddsi.logistica.service;

import com.ddsi.logistica.metricas.MetricasNegocio;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.errors.*;
import com.ddsi.logistica.mapper.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class GestorEntrega {

    private static final Logger log = LoggerFactory.getLogger(GestorEntrega.class);

    public static final String JUSTIFICACION_SIN_CONFIRMACION =
            "La entidad beneficiaria no confirmó la recepción el día de llegada del camión";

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

    public List<EntregaDTO> buscarEntregas(Estado estado, UUID entidad, String patente) {
        List<Entrega> base;
        if (estado != null && entidad != null) {
            base = entregaRepository.findByEstadoAndUuidEntidad(estado, entidad);
        } else if (estado != null) {
            base = entregaRepository.findByEstado(estado);
        } else if (entidad != null) {
            base = entregaRepository.findByUuidEntidad(entidad);
        } else {
            base = entregaRepository.findAll();
        }

        return base.stream()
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
        return this.agregarFotosConfirmacion(uuid, foto == null ? List.of() : List.of(foto));
    }

    public EntregaDTO agregarFotosConfirmacion(UUID uuid, List<String> fotos) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        entrega.agregarFotosConfirmacion(fotos);
        return mapper.toDTO(entregaRepository.save(entrega));
    }

    public EntregaDTO registrarEntregaExitosa(UUID uuid) {
        return this.registrarEntregaExitosa(uuid, List.of());
    }

    public EntregaDTO registrarEntregaExitosa(UUID uuid, List<String> fotos) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        if (!entrega.puedeConfirmarse(LocalDateTime.now())) {
            throw new PlazoDeConfirmacionVencidoException();
        }
        entrega.agregarFotosConfirmacion(fotos);
        entrega.setEstadoEntrega(Estado.ENTREGADA);
        entrega = entregaRepository.save(entrega);

        Notificacion notificacion = new Notificacion(
                TipoNotificacion.ENTREGA_EXITOSA,

                entrega.getDonaciones().stream().map(DonacionIndependiente::getUuid).collect(Collectors.toCollection(ArrayList::new)),

                new ArrayList<>(List.of(entrega.getRazonSocial())),

                gestorRuta.getMapa(entrega.getParada().getRuta().getUuid()),

                gestorRuta.buscarRuta(entrega.getParada().getRuta().getUuid()).getCamion().getPatente(),

                LocalDateTime.now(),

                null
        );
        notificacionesRepository.save(notificacion);
        MetricasNegocio.entregaFinalizada("ENTREGADA");

        return mapper.toDTO(entrega);
    }

    public int registrarEntregasNoConfirmadas(LocalDateTime ahora) {
        int marcadas = 0;

        for (Entrega entrega : entregaRepository.findByEstado(Estado.EN_TRASLADO)) {
            if (!entrega.plazoDeConfirmacionVencido(ahora)) {
                continue;
            }
            try {
                this.registrarEntregaFallida(
                        entrega.getUuid(),
                        JUSTIFICACION_SIN_CONFIRMACION
                );
                marcadas++;
            } catch (RuntimeException e) {
                log.warn("No se pudo marcar como no recibida la entrega {}: {}",
                        entrega.getUuid(), e.getMessage());
            }
        }

        return marcadas;
    }

    public EntregaDTO registrarEntregaFallida(UUID uuid, String justificacion) {
        Entrega entrega = entregaRepository.findById(uuid).orElseThrow(EntregaNotFoundException::new);
        if (entrega.getEstado() != Estado.EN_TRASLADO) throw new TransicionDeEstadoDeEntregaNoValidoException();
        entrega.setEstadoEntrega(Estado.NO_RECIBIDA);
        entrega = entregaRepository.save(entrega);

        Notificacion notificacion = new Notificacion(
                TipoNotificacion.ENTREGA_FALLIDA,

                entrega.getDonaciones().stream().map(DonacionIndependiente::getUuid).collect(Collectors.toCollection(ArrayList::new)),

                new ArrayList<>(List.of(entrega.getRazonSocial())),

                gestorRuta.getMapa(entrega.getParada().getRuta().getUuid()),

                gestorRuta.buscarRuta(entrega.getParada().getRuta().getUuid()).getCamion().getPatente(),

                LocalDateTime.now(),

                justificacion
        );

        notificacionesRepository.save(notificacion);
        MetricasNegocio.entregaFinalizada("NO_RECIBIDA");
        return mapper.toDTO(entrega);
    }
}