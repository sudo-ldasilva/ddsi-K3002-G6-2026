package com.ddsi.donaciones;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.test.util.ReflectionTestUtils;

import com.ddsi.donaciones.broker.BrokerLogistica;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.BienRepository;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import com.ddsi.donaciones.repository.DonacionRepository;
import com.ddsi.donaciones.service.GestorDirecciones;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorDonantes;
import com.ddsi.donaciones.service.IncentivosService;
import com.ddsi.donaciones.service.NotificacionDispatcherService;
import com.ddsi.donaciones.service.StrategyEntregaExitosa;
import com.ddsi.donaciones.service.StrategyEntregaFallida;
import com.ddsi.donaciones.service.StrategyInicioRuta;

/**
 * Arma el "mini sistema" para los tests de integración de donaciones.
 *
 * REALES:   GestorDonaciones, las 3 strategies de notificación de logística, Mapper y todo el dominio.
 * MOCKEADOS (los bordes del sistema): repositorios (BD), BrokerLogistica (RabbitMQ),
 *           IncentivosService y NotificacionDispatcherService (REST a otros microservicios),
 *           GestorDonantes y GestorDirecciones (otros gestores, no son el foco acá).
 *
 * El repositorio de donaciones independientes se simula "en memoria" con un Map, así
 * findById / save se comportan como una BD de verdad.
 */
final class ContextoDonaciones {

    final DonacionRepository donacionRepository = mock(DonacionRepository.class);
    final DonacionIndependienteRepository donacionIndependienteRepository = mock(DonacionIndependienteRepository.class);
    final BienRepository bienRepository = mock(BienRepository.class);
    final GestorDonantes gestorDonantes = mock(GestorDonantes.class);
    final GestorDirecciones gestorDirecciones = mock(GestorDirecciones.class);
    final BrokerLogistica brokerLogistica = mock(BrokerLogistica.class);
    final IncentivosService incentivosService = mock(IncentivosService.class);
    final NotificacionDispatcherService dispatcher = mock(NotificacionDispatcherService.class);
    final Mapper mapper = new Mapper();

    final GestorDonaciones gestor;

    private final Map<UUID, DonacionIndependiente> independientes = new HashMap<>();

    ContextoDonaciones() {
        // En producción Spring resuelve la dependencia circular (gestor <-> strategies) con @Lazy.
        // Acá creamos las strategies sin gestor, creamos el gestor y después las "enchufamos".
        StrategyInicioRuta inicioRuta = new StrategyInicioRuta(null, dispatcher);
        StrategyEntregaExitosa entregaExitosa = new StrategyEntregaExitosa(null, dispatcher, incentivosService);
        StrategyEntregaFallida entregaFallida = new StrategyEntregaFallida(null, dispatcher);

        gestor = new GestorDonaciones(mapper, gestorDonantes, donacionRepository, donacionIndependienteRepository,
                bienRepository, brokerLogistica, inicioRuta, entregaExitosa, entregaFallida,
                gestorDirecciones, incentivosService);

        ReflectionTestUtils.setField(inicioRuta, "gestorDonaciones", gestor);
        ReflectionTestUtils.setField(entregaExitosa, "gestorDonaciones", gestor);
        ReflectionTestUtils.setField(entregaFallida, "gestorDonaciones", gestor);

        when(donacionIndependienteRepository.findById(any(UUID.class)))
                .thenAnswer(inv -> Optional.ofNullable(independientes.get(inv.<UUID>getArgument(0))));
        when(donacionIndependienteRepository.save(any(DonacionIndependiente.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(donacionRepository.save(any(Donacion.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    /** "Inserta" una donación independiente en la BD simulada. */
    DonacionIndependiente persistir(DonacionIndependiente di) {
        independientes.put(di.getUuid(), di);
        return di;
    }
}
