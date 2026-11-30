package com.ddsi.logistica.service;

import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.errors.*;

import java.time.LocalDate;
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
    private EntregaRepository entregaRepository;
    private Mapper mapper;
    private ArmadorDeEntregas armadorDeEntregas;
    private ArmadorDeRuta armadorDeRuta;

    public GestorRuta(GestorCamion gestorCamion, GestorEntrega gestorEntrega, GestorDireccion gestorDireccion, DonacionIndependienteRepository donacionIndependienteRepository, NotificacionesRepository notificacionesRepository, RutaRepository rutaRepository, Mapper mapper, ArmadorDeEntregas armadorDeEntregas, ArmadorDeRuta armadorDeRuta, EntregaRepository entregaRepository) {
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.gestorDireccion = gestorDireccion;
        this.notificacionesRepository = notificacionesRepository;
        this.rutaRepository = rutaRepository;
        this.mapper = mapper;
        this.gestorCamion = gestorCamion;
        this.gestorEntrega = gestorEntrega;
        this.armadorDeEntregas = armadorDeEntregas;
        this.armadorDeRuta = armadorDeRuta;
        this.entregaRepository = entregaRepository;
    }

    public String getMapa(UUID uuid) {
        return this.buscarRuta(uuid).crearMapa();
    }

    @Transactional
    public ArrayList<RutaDTO> crearRutas(List<DonacionIndependienteDTO> donacionesdto) {
        ArrayList<DonacionIndependiente> donaciones = donacionesdto.stream()
                                                                   .map(d -> new DonacionIndependiente(
                                                                        d.getUUID(),
                                                                        d.getPeso(),
                                                                        d.getVolumen(),
                                                                        d.getUuidEntidad(),
                                                                        d.getUuidDonante(),
                                                                        d.getRazonSocial(),
                                                                        gestorDireccion.getDireccion(d.getDireccionEntidad()),
                                                                        gestorDireccion.getDireccion(d.getDireccionDeposito())
                                                                   ))
                                                                   .collect(Collectors.toCollection(ArrayList::new));
        donacionIndependienteRepository.saveAll(donaciones);

        List<Camion> camionesDisponibles = gestorCamion.getCamionesDisponibles();

        armadorDeEntregas.armarEntregas(donaciones);

        List<Ruta> rutasNuevas = armadorDeRuta.crearRuta(gestorEntrega.obtenerEntregasPendientes(), camionesDisponibles);

        return rutasNuevas.stream().map(r -> mapper.toDTO(r)).collect(Collectors.toCollection(ArrayList::new));
    }

    public Ruta buscarRuta(UUID uuid) throws RutaNotFoundException {
        return rutaRepository.findById(uuid).orElseThrow(RutaNotFoundException::new);
    }

    public List<RutaDTO> getRutasActivas(UUID donanteUuid, UUID entidadUuid) {
        List<Entrega> entregas;
        if (donanteUuid != null) {
            entregas = entregaRepository.findByEstadoAndUuidDonante(Estado.EN_TRASLADO, donanteUuid);
        } else if (entidadUuid != null) {
            entregas = entregaRepository.findByEstadoAndUuidEntidad(Estado.EN_TRASLADO, entidadUuid);
        } else {
            entregas = entregaRepository.findByEstado(Estado.EN_TRASLADO);
        }

        List<UUID> ids = entregas.stream()
                                 .map(Entrega::getUUID)
                                 .toList();

        List<Ruta> rutas = ids.isEmpty() ? List.of() : rutaRepository.findByEntregaIds(ids);

        return rutas.stream().map(mapper::toDTO).toList();
    }

    public List<RutaDTO> getRutasDeHoy() {
        return rutaRepository.findByFecha(LocalDate.now()).stream().map(mapper::toDTO).toList();
    }

    /**
     * Búsqueda con filtros dinámicos (los que vienen en null no se aplican).
     * El rango de fechas es inclusivo en ambos extremos. Orden: fecha más reciente primero.
     */
    public List<RutaDTO> buscarRutas(LocalDate desde, LocalDate hasta, String patente) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) throw new FiltroInvalidoException("fechaDesde es posterior a fechaHasta");

        return rutaRepository.findAll()
                             .stream()
                             .filter(r -> desde == null || (r.getFecha() != null && !r.getFecha().isBefore(desde)))
                             .filter(r -> hasta == null || (r.getFecha() != null && !r.getFecha().isAfter(hasta)))
                             .filter(r -> patente == null || patente.isBlank()
                                     || (r.getCamion() != null && patente.trim().equalsIgnoreCase(r.getCamion().getPatente())))
                             .sorted(Comparator.comparing(Ruta::getFecha, Comparator.nullsLast(Comparator.reverseOrder())))
                             .map(r -> mapper.toDTO(r))
                             .toList();
    }

    public RutaDTO registrarInicioDeRuta(UUID uuid) {
        Ruta ruta = rutaRepository.findById(uuid).orElseThrow(RutaNotFoundException::new);
        ruta.getParadas()
            .stream()
            .flatMap(p -> p.getEntregas().stream())
            .forEach(e -> {
                if (e.getEstado() != Estado.PENDIENTE) throw new TransicionDeEstadoDeEntregaNoValidoException();
                e.setEstadoEntrega(Estado.EN_TRASLADO);
                entregaRepository.save(e);
            });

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
