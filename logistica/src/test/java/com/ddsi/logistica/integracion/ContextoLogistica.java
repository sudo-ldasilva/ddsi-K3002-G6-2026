package com.ddsi.logistica.integracion;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.test.util.ReflectionTestUtils;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.CamionRepository;
import com.ddsi.logistica.repository.DireccionRepository;
import com.ddsi.logistica.repository.DonacionIndependienteRepository;
import com.ddsi.logistica.repository.EntregaRepository;
import com.ddsi.logistica.repository.NotificacionesRepository;
import com.ddsi.logistica.repository.ParadaRepository;
import com.ddsi.logistica.repository.RutaRepository;
import com.ddsi.logistica.service.GestorCamion;
import com.ddsi.logistica.service.GestorDireccion;
import com.ddsi.logistica.service.GestorEntrega;
import com.ddsi.logistica.service.GestorRuta;
import com.ddsi.logistica.service.ArmadorDeEntregas;
import com.ddsi.logistica.service.ArmadorDeRuta;
import com.ddsi.logistica.service.OptimizadorRutaService;

/**
 * "Mini sistema" de Logística: gestores y Mapper REALES, y los repositorios de Mongo simulados EN MEMORIA
 * (guardan y devuelven lo mismo que haría Mongo, incluido que findById de una Direccion devuelve una COPIA
 * nueva en cada consulta, como hace Spring Data Mongo).
 */
final class ContextoLogistica {

    final CamionRepository camionRepository = mock(CamionRepository.class);
    final EntregaRepository entregaRepository = mock(EntregaRepository.class);
    final DireccionRepository direccionRepository = mock(DireccionRepository.class);
    final DonacionIndependienteRepository donacionRepository = mock(DonacionIndependienteRepository.class);
    final RutaRepository rutaRepository = mock(RutaRepository.class);
    final ParadaRepository paradaRepository = mock(ParadaRepository.class);
    final NotificacionesRepository notificacionesRepository = mock(NotificacionesRepository.class);
    final Mapper mapper = new Mapper();

    final GestorCamion gestorCamion;
    final GestorDireccion gestorDireccion;
    final GestorEntrega gestorEntrega;
    final GestorRuta gestorRuta;
    final ArmadorDeEntregas armadorDeEntregas;
    final ArmadorDeRuta armadorDeRuta;
    final OptimizadorRutaService optimizador;

    final List<Camion> camiones = new ArrayList<>();
    final Map<UUID, Entrega> entregas = new HashMap<>();
    final Map<UUID, Ruta> rutas = new HashMap<>();
    final Map<UUID, Direccion> direcciones = new HashMap<>();
    final List<Notificacion> notificaciones = new ArrayList<>();

    ContextoLogistica() {
        gestorCamion = new GestorCamion(camionRepository, mapper);
        gestorDireccion = new GestorDireccion(direccionRepository);
        // En producción Spring resuelve el ciclo GestorEntrega <-> GestorRuta con @Lazy; acá lo cerramos a mano.
        gestorEntrega = new GestorEntrega(null, entregaRepository, notificacionesRepository, mapper);
        armadorDeEntregas = new ArmadorDeEntregas(gestorCamion, entregaRepository);
        optimizador = new OptimizadorRutaService();
        armadorDeRuta = new ArmadorDeRuta(optimizador, paradaRepository, rutaRepository, entregaRepository, camionRepository);
        gestorRuta = new GestorRuta(gestorCamion, gestorEntrega, gestorDireccion, donacionRepository,
                notificacionesRepository, rutaRepository, mapper, armadorDeEntregas, armadorDeRuta, entregaRepository);
        ReflectionTestUtils.setField(gestorEntrega, "gestorRuta", gestorRuta);

        // ---- camiones
        when(camionRepository.findByDisponibleTrueAndActivoTrue()).thenAnswer(inv ->
                camiones.stream().filter(c -> c.getDisponible() && c.getActivo()).toList());
        when(camionRepository.findByActivoTrue()).thenAnswer(inv ->
                camiones.stream().filter(c -> c.getActivo()).toList());
        when(camionRepository.existsByActivoTrueAndCapacidadCargaGreaterThanEqualAndCapacidadVolumenGreaterThanEqual(
                anyDouble(), anyDouble())).thenAnswer(inv -> {
                    double peso = inv.getArgument(0);
                    double volumen = inv.getArgument(1);
                    return camiones.stream().anyMatch(c -> c.getDisponible() && c.getActivo() && c.soportaEntrega(peso, volumen));
                });
        when(camionRepository.findById(anyString())).thenAnswer(inv ->
                camiones.stream().filter(c -> c.getPatente().equals(inv.getArgument(0))).findFirst());
        when(camionRepository.save(any(Camion.class))).thenAnswer(inv -> inv.getArgument(0));

        // ---- entregas
        when(entregaRepository.findById(any(UUID.class))).thenAnswer(inv ->
                Optional.ofNullable(entregas.get(inv.<UUID>getArgument(0))));
        when(entregaRepository.save(any(Entrega.class))).thenAnswer(inv -> {
            Entrega e = inv.getArgument(0);
            entregas.put(e.getUUID(), e);
            return e;
        });
        when(entregaRepository.saveAll(anyIterable())).thenAnswer(inv -> {
            Iterable<Entrega> aGuardar = inv.getArgument(0);
            List<Entrega> guardadas = new ArrayList<>();
            aGuardar.forEach(e -> { entregas.put(e.getUUID(), e); guardadas.add(e); });
            return guardadas;
        });
        when(entregaRepository.findAllByEstadoAndParadaIsNull(any(Estado.class))).thenAnswer(inv ->
                entregas.values().stream().filter(e -> e.getEstado() == inv.<Estado>getArgument(0))
                        .collect(java.util.stream.Collectors.toCollection(ArrayList::new)));

        // ---- rutas
        when(rutaRepository.findById(any(UUID.class))).thenAnswer(inv ->
                Optional.ofNullable(rutas.get(inv.<UUID>getArgument(0))));
        when(rutaRepository.saveAll(anyIterable())).thenAnswer(inv -> {
            Iterable<Ruta> aGuardar = inv.getArgument(0);
            List<Ruta> guardadas = new ArrayList<>();
            aGuardar.forEach(r -> { rutas.put(r.getUUID(), r); guardadas.add(r); });
            return guardadas;
        });

        // ---- direcciones (findById devuelve una copia, como Mongo)
        when(direccionRepository.findById(any(UUID.class))).thenAnswer(inv -> {
            Direccion guardada = direcciones.get(inv.<UUID>getArgument(0));
            return Optional.ofNullable(guardada == null ? null : copia(guardada));
        });
        when(direccionRepository.save(any(Direccion.class))).thenAnswer(inv -> {
            Direccion d = inv.getArgument(0);
            direcciones.put(d.getUuid(), d);
            return d;
        });

        // ---- notificaciones
        when(notificacionesRepository.save(any(Notificacion.class))).thenAnswer(inv -> {
            Notificacion n = inv.getArgument(0);
            notificaciones.add(n);
            return n;
        });
        when(notificacionesRepository.findAll()).thenAnswer(inv -> new ArrayList<>(notificaciones));
        org.mockito.Mockito.doAnswer(inv -> { notificaciones.clear(); return null; })
                .when(notificacionesRepository).deleteAll();
        org.mockito.Mockito.doAnswer(inv -> {
                    Iterable<Notificacion> leidas = inv.getArgument(0);
                    leidas.forEach(leida -> notificaciones.removeIf(n -> n == leida));
                    return null;
                })
                .when(notificacionesRepository).deleteAll(org.mockito.ArgumentMatchers.<Iterable<Notificacion>>any());
    }

    static Direccion copia(Direccion d) {
        return new Direccion(d.getUuid(), d.getDireccion(), d.getCiudad(), d.getPais(), d.getLatitud(), d.getLongitud());
    }

    Direccion guardarDireccion(Direccion direccion) {
        direcciones.put(direccion.getUuid(), direccion);
        return direccion;
    }

    Camion agregarCamion(String patente, float volumen, float carga) {
        Camion camion = new Camion(patente, volumen, carga, 3f, true);
        camiones.add(camion);
        return camion;
    }

    /**
     * Arma y "persiste" una ruta como la dejaría crearRutas: parada en el depósito (sin entregas) + parada en la
     * entidad con su entrega.
     */
    Entrega rutaConUnaEntrega(Camion camion, Direccion deposito, Direccion direccionEntidad, String razonSocial,
                              DonacionIndependiente... donaciones) {
        double peso = 0;
        double volumen = 0;
        for (DonacionIndependiente d : donaciones) {
            peso += d.getPeso();
            volumen += d.getVolumen();
        }
        Entrega entrega = new Entrega(new ArrayList<>(List.of(donaciones)), razonSocial, UUID.randomUUID(), UUID.randomUUID(), direccionEntidad, deposito,
                (float) peso, (float) volumen);
        Parada paradaDeposito = new Parada(new ArrayList<>(), deposito, null);
        Parada paradaEntidad = new Parada(new ArrayList<>(List.of(entrega)), direccionEntidad, null);
        Ruta ruta = new Ruta(new ArrayList<>(List.of(paradaDeposito, paradaEntidad)), camion, LocalDate.now());
        paradaDeposito.setRuta(ruta);
        paradaEntidad.setRuta(ruta);
        entrega.setParada(paradaEntidad);
        entregas.put(entrega.getUUID(), entrega);
        rutas.put(ruta.getUUID(), ruta);
        return entrega;
    }
}
