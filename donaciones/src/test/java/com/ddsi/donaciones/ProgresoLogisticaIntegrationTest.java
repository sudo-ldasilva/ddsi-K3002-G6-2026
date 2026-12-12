package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.dto.TipoNotificacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.springframework.web.client.RestClientException;

import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.errors.ErrorConexionConIncentivosException;
import com.ddsi.donaciones.errors.LogisticaNoDisponibleException;

/**
 * CASO DE USO: "Avance de una entrega informado por Logística"
 *
 * Cada minuto Donaciones le pide el progreso a Logística (vía RabbitMQ). Cada notificación puede ser
 * INICIO_RUTA / ENTREGA_EXITOSA / ENTREGA_FALLIDA y dispara una strategy distinta que cambia el estado de la
 * donación independiente, avisa a Incentivos (si fue exitosa) y notifica al donante y a la entidad beneficiaria.
 *
 * Integran (REALES): GestorDonaciones -> Strategy* -> dominio + Mapper.
 * Mocks: repositorios, BrokerLogistica, IncentivosService, NotificacionDispatcherService.
 */
class ProgresoLogisticaIntegrationTest {

    private static final String TELEFONO_ENTIDAD = "1144445555";

    private ContextoDonaciones ctx;
    private PersonaHumana donante;
    private DonacionIndependiente donacionInd;
    private Bien bienMesa;
    private Subcategoria mesa;
    private EntidadBeneficiaria entidad;
    private NecesidadIndividual necesidad;
    private Donacion donacion;

    @BeforeEach
    void setUp() {
        ctx = new ContextoDonaciones();
        donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        mesa = Fixtures.subcategoria(1, "Mesa", false, false);
        bienMesa = Fixtures.bien(10, mesa);
        entidad = Fixtures.entidad("Comedor Esperanza", TELEFONO_ENTIDAD);
        necesidad = Fixtures.necesidad(entidad, mesa, 10);
        donacion = Fixtures.donacion(donante, new BienDonado(2, bienMesa, null));
        donacionInd = nuevaDonacionAsignada(EstadoDeDonacion.LISTA_PARA_ENTREGAR);
    }

    private DonacionIndependiente nuevaDonacionAsignada(EstadoDeDonacion estado) {
        return ctx.persistir(Fixtures.independiente(donacion, mesa, necesidad, estado, new BienDonado(2, bienMesa, null)));
    }

    private NotificacionLogisticaDTO notificacion(TipoNotificacion tipo, List<UUID> donaciones, String justificacion) {
        return new NotificacionLogisticaDTO(tipo, donaciones, List.of(entidad.getRazonSocial()),
                "http://mapa/ruta-1", "AB123CD", LocalDateTime.of(2026, 11, 7, 10, 30), justificacion);
    }

    //Matcher de la lista de contactos de la entidad: WhatsApp + SMS al teléfono de la entidad.
    private static ArgumentMatcher<List<Contacto>> contactosDeLaEntidad() {
        return lista -> lista != null
                && lista.size() == 2
                && lista.stream().allMatch(c -> TELEFONO_ENTIDAD.equals(c.getDireccion()))
                && lista.stream().map(Contacto::getTipoContacto).collect(Collectors.toSet())
                .equals(Set.of(TipoContacto.WHATSAPP, TipoContacto.SMS));
    }

    // ================================================================== INICIO_RUTA

    @Test
    @DisplayName("INICIO_RUTA: la donación pasa a EN_TRASLADO y se avisa al donante y a la entidad con el mapa")
    void inicioRuta() {
        ctx.gestor.procesarNotificacion(notificacion(TipoNotificacion.INICIO_RUTA, List.of(donacionInd.getUuid()), null));

        assertEquals(EstadoDeDonacion.EN_TRASLADO, donacionInd.getEstadoActual().getEstado());
        verify(ctx.dispatcher).notificar(eq(donante.getMediosDeContacto()), contains("http://mapa/ruta-1"), eq(donante.getId()));
        verify(ctx.dispatcher).notificar(argThat(contactosDeLaEntidad()), contains("http://mapa/ruta-1"), eq(entidad.getUuid()));
        verifyNoInteractions(ctx.incentivosService);   // iniciar la ruta no suma nada a Incentivos
    }

    @Test
    @DisplayName("INICIO_RUTA con varias donaciones: se procesan todas")
    void inicioRutaVariasDonaciones() {
        DonacionIndependiente otra = nuevaDonacionAsignada(EstadoDeDonacion.LISTA_PARA_ENTREGAR);

        ctx.gestor.procesarNotificacion(
                notificacion(TipoNotificacion.INICIO_RUTA, List.of(donacionInd.getUuid(), otra.getUuid()), null));

        assertEquals(EstadoDeDonacion.EN_TRASLADO, donacionInd.getEstadoActual().getEstado());
        assertEquals(EstadoDeDonacion.EN_TRASLADO, otra.getEstadoActual().getEstado());
    }

    // ================================================================== ENTREGA_EXITOSA

    @Test
    @DisplayName("ENTREGA_EXITOSA: pasa a ENTREGADA, se avisa a Incentivos y se notifica con el comprobante")
    void entregaExitosa() {
        ctx.gestor.procesarNotificacion(notificacion(TipoNotificacion.ENTREGA_EXITOSA, List.of(donacionInd.getUuid()), null));

        assertEquals(EstadoDeDonacion.ENTREGADA, donacionInd.getEstadoActual().getEstado());
        verify(ctx.incentivosService).marcarEntregada(donacionInd.getUuid());
        verify(ctx.dispatcher).notificar(eq(donante.getMediosDeContacto()), contains("AB123CD"), eq(donante.getId()));
        verify(ctx.dispatcher).notificar(argThat(contactosDeLaEntidad()), contains("AB123CD"), eq(entidad.getUuid()));
    }

    @Test
    @DisplayName("ENTREGA_EXITOSA: donaciones crea el comprobante con las fotos que reenvía logística")
    void entregaExitosaCreaElComprobante() {
        ctx.gestor.procesarNotificacion(new NotificacionLogisticaDTO(TipoNotificacion.ENTREGA_EXITOSA,
                List.of(donacionInd.getUuid()), List.of(entidad.getRazonSocial()), "http://mapa/ruta-1", "AB123CD",
                LocalDateTime.of(2026, 11, 7, 10, 30), null, List.of("https://foto-1", "https://foto-2")));

        ComprobanteRecepcion comprobante = donacionInd.getComprobante();
        assertNotNull(comprobante);
        assertEquals("AB123CD", comprobante.getCamion());
        assertEquals(LocalDateTime.of(2026, 11, 7, 10, 30), comprobante.getFechaHora());
        assertEquals(List.of("https://foto-1", "https://foto-2"), comprobante.getFotos());
    }

    @Test
    @DisplayName("ENTREGA_EXITOSA: si Incentivos está caído falla el procesamiento y NO se avisa a nadie")
    void entregaExitosaConIncentivosCaido() {
        doThrow(new ErrorConexionConIncentivosException()).when(ctx.incentivosService).marcarEntregada(any(UUID.class));

        assertThrows(ErrorConexionConIncentivosException.class, () ->
                ctx.gestor.procesarNotificacion(notificacion(TipoNotificacion.ENTREGA_EXITOSA, List.of(donacionInd.getUuid()), null)));

        verifyNoInteractions(ctx.dispatcher);
    }

    @Test
    @DisplayName("ENTREGA_EXITOSA: si el servicio de Notificaciones está caído el estado se actualiza igual")
    void entregaExitosaConNotificacionesCaido() {
        doThrow(new RestClientException("notificaciones caído"))
                .when(ctx.dispatcher).notificar(any(), any(String.class), any());

        // Logística borra la notificación al entregarla: si el aviso fallido cortara el procesamiento, el cambio se perdería
        ctx.gestor.procesarNotificacion(notificacion(TipoNotificacion.ENTREGA_EXITOSA, List.of(donacionInd.getUuid()), null));

        assertEquals(EstadoDeDonacion.ENTREGADA, donacionInd.getEstadoActual().getEstado());
    }

    @Test
    @DisplayName("INICIO_RUTA: si el servicio de Notificaciones está caído la donación queda EN_TRASLADO igual")
    void inicioRutaConNotificacionesCaido() {
        doThrow(new RestClientException("notificaciones caído"))
                .when(ctx.dispatcher).notificar(any(), any(String.class), any());

        ctx.gestor.procesarNotificacion(notificacion(TipoNotificacion.INICIO_RUTA, List.of(donacionInd.getUuid()), null));

        assertEquals(EstadoDeDonacion.EN_TRASLADO, donacionInd.getEstadoActual().getEstado());
    }

    // ================================================================== ENTREGA_FALLIDA

    @Test
    @DisplayName("ENTREGA_FALLIDA con un motivo reasignable: queda ENTREGA_FALLIDA y vuelve a EN_DEPOSITO")
    void entregaFallidaReasignable() {
        ctx.gestor.procesarNotificacion(
                notificacion(TipoNotificacion.ENTREGA_FALLIDA, List.of(donacionInd.getUuid()), "No había nadie en la entidad"));

        assertEquals(List.of(EstadoDeDonacion.EN_DEPOSITO, EstadoDeDonacion.LISTA_PARA_ENTREGAR,
                        EstadoDeDonacion.ENTREGA_FALLIDA, EstadoDeDonacion.EN_DEPOSITO),
                Fixtures.historial(donacionInd));
        verify(ctx.dispatcher).notificar(eq(donante.getMediosDeContacto()), contains("No había nadie en la entidad"), eq(donante.getId()));
        verify(ctx.dispatcher).notificar(argThat(contactosDeLaEntidad()), contains("No había nadie en la entidad"), eq(entidad.getUuid()));
    }

    @Test
    @DisplayName("ENTREGA_FALLIDA porque la donación venció: queda ENTREGA_FALLIDA y NO vuelve al depósito")
    void entregaFallidaPorVencimiento() {
        ctx.gestor.procesarNotificacion(notificacion(TipoNotificacion.ENTREGA_FALLIDA, List.of(donacionInd.getUuid()), "vencida"));

        assertEquals(EstadoDeDonacion.ENTREGA_FALLIDA, donacionInd.getEstadoActual().getEstado());
    }

    // ================================================================== alternativas comunes

    @Test
    @DisplayName("Si la donación independiente no existe -> DonacionIndependienteNotFoundException y no se notifica a nadie")
    void donacionInexistente() {
        assertThrows(DonacionIndependienteNotFoundException.class, () ->
                ctx.gestor.procesarNotificacion(notificacion(TipoNotificacion.ENTREGA_FALLIDA, List.of(UUID.randomUUID()), null)));

        verifyNoInteractions(ctx.dispatcher);
    }

    // ================================================================== recibirProgresoLogistica (scheduler)

    @Test
    @DisplayName("Scheduler: si Logística no está disponible explota y no modifica nada")
    void schedulerLogisticaNoDisponible() {
        when(ctx.brokerLogistica.obtenerProgreso()).thenThrow(new LogisticaNoDisponibleException("rabbit caído"));

        assertThrows(LogisticaNoDisponibleException.class, ctx.gestor::recibirProgresoLogistica);

        verifyNoInteractions(ctx.dispatcher, ctx.incentivosService);
        assertEquals(EstadoDeDonacion.LISTA_PARA_ENTREGAR, donacionInd.getEstadoActual().getEstado());
    }

    @Test
    @DisplayName("Scheduler: sin novedades de Logística no pasa nada")
    void schedulerSinNovedades() {
        when(ctx.brokerLogistica.obtenerProgreso()).thenReturn(List.of());

        assertDoesNotThrow(ctx.gestor::recibirProgresoLogistica);

        verifyNoInteractions(ctx.dispatcher, ctx.incentivosService);
    }

    @Test
    @DisplayName("Scheduler: procesa en orden todas las notificaciones recibidas")
    void schedulerProcesaTodas() {
        DonacionIndependiente otra = nuevaDonacionAsignada(EstadoDeDonacion.LISTA_PARA_ENTREGAR);
        when(ctx.brokerLogistica.obtenerProgreso()).thenReturn(List.of(
                notificacion(TipoNotificacion.INICIO_RUTA, List.of(donacionInd.getUuid()), null),
                notificacion(TipoNotificacion.ENTREGA_EXITOSA, List.of(otra.getUuid()), null)));

        ctx.gestor.recibirProgresoLogistica();

        assertEquals(EstadoDeDonacion.EN_TRASLADO, donacionInd.getEstadoActual().getEstado());
        assertEquals(EstadoDeDonacion.ENTREGADA, otra.getEstadoActual().getEstado());
    }

    @Test
    @DisplayName("Scheduler: si una notificación falla se loguea y se sigue con el resto del lote")
    void schedulerSigueAunqueUnaNotificacionFalle() {
        when(ctx.brokerLogistica.obtenerProgreso()).thenReturn(List.of(
                notificacion(TipoNotificacion.ENTREGA_FALLIDA, List.of(UUID.randomUUID()), null),   // no existe -> falla
                notificacion(TipoNotificacion.INICIO_RUTA, List.of(donacionInd.getUuid()), null)));

        assertDoesNotThrow(ctx.gestor::recibirProgresoLogistica);

        assertEquals(EstadoDeDonacion.EN_TRASLADO, donacionInd.getEstadoActual().getEstado());
    }

    // ================================================================== enviarDonacionesAsignadas (scheduler)

    @Test
    @DisplayName("Envío de rutas: arma el pedido (peso, volumen, direcciones) y pasa las donaciones a LISTA_PARA_ENTREGAR")
    void envioConAsignadas() {
        DonacionIndependiente asignada = nuevaDonacionAsignada(EstadoDeDonacion.ASIGNACION_REALIZADA);
        when(ctx.donacionIndependienteRepository.findDonacionesEnEstadoAsignada()).thenReturn(List.of(asignada));

        ctx.gestor.enviarDonacionesAsignadas();

        verify(ctx.brokerLogistica).enviarSolicitudDeRutas(argThat(pedido -> pedido.size() == 1
                && pedido.get(0).getUuid().equals(asignada.getUuid())
                && pedido.get(0).getPeso() == 4.0        // 2 unidades * 2.0 kg
                && pedido.get(0).getVolumen() == 2.0     // 2 unidades * 1.0 m3
                && pedido.get(0).getRazonSocial().equals("Comedor Esperanza")
                && pedido.get(0).getDireccionEntidad().getDireccion().equals("Av. Siempreviva 742")
                && pedido.get(0).getDireccionEntidad().getCiudad().equals("CABA")
                && pedido.get(0).getDireccionDeposito().getDireccion().equals("Deposito 1")
                && pedido.get(0).getDireccionDeposito().getPais().equals("Argentina")));
        assertEquals(EstadoDeDonacion.LISTA_PARA_ENTREGAR, asignada.getEstadoActual().getEstado());
        verify(ctx.donacionIndependienteRepository).save(asignada);
    }

    @Test
    @DisplayName("Envío de rutas: si ninguna instancia de Logística acepta el pedido, las donaciones NO cambian de estado")
    void envioConLogisticaCaida() {
        DonacionIndependiente asignada = nuevaDonacionAsignada(EstadoDeDonacion.ASIGNACION_REALIZADA);
        when(ctx.donacionIndependienteRepository.findDonacionesEnEstadoAsignada()).thenReturn(List.of(asignada));
        when(ctx.brokerLogistica.enviarSolicitudDeRutas(any()))
                .thenThrow(new LogisticaNoDisponibleException("ninguna instancia disponible"));

        assertThrows(LogisticaNoDisponibleException.class, () -> ctx.gestor.enviarDonacionesAsignadas());

        assertEquals(EstadoDeDonacion.ASIGNACION_REALIZADA, asignada.getEstadoActual().getEstado());
        verify(ctx.donacionIndependienteRepository, never()).save(any(DonacionIndependiente.class));
    }
}
