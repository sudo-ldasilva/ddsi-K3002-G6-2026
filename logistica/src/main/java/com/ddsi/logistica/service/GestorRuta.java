package com.ddsi.logistica.service;

import com.ddsi.logistica.domain.Rutas.ArmadoDeMapaGoogleMaps;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.errors.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GestorRuta {

    private GestorCamion gestorCamion;
    private GestorEntrega gestorEntrega;
    private DonacionIndependienteRepository donacionIndependienteRepository;
    private NotificacionesRepository notificacionesRepository;
    private RutaRepository rutaRepository;
    private GestorDireccion gestorDireccion;
    private ParadaRepository paradaRepository;
    private Mapper mapper;
    private CalculoDeRutaAleatoria algoritmo;

    public GestorRuta(GestorCamion gestorCamion, GestorEntrega gestorEntrega, GestorDireccion gestorDireccion, DonacionIndependienteRepository donacionIndependienteRepository, NotificacionesRepository notificacionesRepository, RutaRepository rutaRepository, ParadaRepository paradaRepository, Mapper mapper, CalculoDeRutaAleatoria algoritmo) {
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.gestorDireccion = gestorDireccion;
        this.notificacionesRepository = notificacionesRepository;
        this.rutaRepository = rutaRepository;
        this.mapper = mapper;
        this.gestorCamion = gestorCamion;
        this.gestorEntrega = gestorEntrega;
        this.paradaRepository = paradaRepository;
        this.algoritmo = algoritmo;
    }

    public String getMapa(UUID uuid) {
        return this.buscarRuta(uuid).crearMapa(new ArmadoDeMapaGoogleMaps());
    }

    @Transactional
    public ArrayList<RutaDTO> crearRutas(List<DonacionIndependienteDTO> donacionesdto) {
        ArrayList<DonacionIndependiente> donaciones = donacionesdto.stream()
                                                                   .map(d -> new DonacionIndependiente(
                                                                        d.getUUID(),
                                                                        d.getPeso(),
                                                                        d.getVolumen(),
                                                                        d.getUuidEntidad(),
                                                                        d.getRazonSocial(),
                                                                        gestorDireccion.getDireccion(d.getDireccionEntidad()),
                                                                        gestorDireccion.getDireccion(d.getDireccionDeposito())
                                                                   ))
                                                                   .collect(Collectors.toCollection(ArrayList::new));
        donacionIndependienteRepository.saveAll(donaciones);

        List<Camion> camionesDisponibles = gestorCamion.getCamionesDisponibles();

        gestorEntrega.armarEntregas(donaciones);

        List<Ruta> rutasNuevas = algoritmo.crearRuta(gestorEntrega.obtenerEntregasPendientes(), camionesDisponibles);

        // Guardo paradas
        rutasNuevas.stream()
                   .flatMap(r -> r.getParadas().stream())
                   .forEach(p -> paradaRepository.save(p));

        // Guardo rutas
        rutaRepository.saveAll(rutasNuevas);

        // Guardo entregas
        rutasNuevas.stream()
                   .flatMap(r -> r.getParadas().stream())
                   .flatMap(p -> p.getEntregas().stream())
                   .forEach(gestorEntrega::actualizarEntrega);

        return rutasNuevas.stream().map(r -> mapper.toDTO(r)).collect(Collectors.toCollection(ArrayList::new));
    }

    public Ruta buscarRuta(UUID uuid) throws RutaNotFoundException {
        return rutaRepository.findById(uuid).orElseThrow(RutaNotFoundException::new);
    }

    public RutaDTO registrarInicioDeRuta(UUID uuid) {
        Ruta ruta = rutaRepository.findById(uuid).orElseThrow(RutaNotFoundException::new);
        ruta.getParadas()
            .stream()
            .flatMap(p -> p.getEntregas().stream())
            .forEach(e -> gestorEntrega.cambiarEstado(e.getUUID(), Estado.EN_TRASLADO));

        Notificacion notificacion = new Notificacion(
            TipoNotificacion.INICIO_RUTA,

            ruta.getParadas()
                .stream()
                .flatMap(p -> p.getEntregas().stream())
                .flatMap(e -> e.getDonaciones().stream())
                .map(DonacionIndependiente::getUUID)
                .collect(Collectors.toCollection(ArrayList::new)),

            ruta.getParadas()
                .stream()
                .map(p -> (p.getEntregas().isEmpty()) ? null : p.getEntregas().getFirst().getRazonSocial())
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new)),

            this.getMapa(ruta.getUUID()),

            ruta.getCamion().getPatente(),

            LocalDateTime.now(),

            null
        );

        notificacionesRepository.save(notificacion);
        return mapper.toDTO(ruta);
    }

    public ArrayList<Notificacion> leerNotificaciones() {
        ArrayList<Notificacion> notificaciones = new ArrayList<>(notificacionesRepository.findAll());
        notificacionesRepository.deleteAll();
        return notificaciones;
    }
}
