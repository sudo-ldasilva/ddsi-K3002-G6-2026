package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.ddsi.donaciones.broker.BrokerLogistica;
import com.ddsi.donaciones.broker.InstanciasLogistica;
import com.ddsi.donaciones.broker.LogisticaBrokerProperties;
import com.ddsi.donaciones.broker.NombresRabbit;
import com.ddsi.donaciones.broker.RegistroInstanciasLogistica;
import com.ddsi.donaciones.dto.DonacionIndependienteLogisticaDTO;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import com.ddsi.donaciones.dto.TipoNotificacion;
import com.ddsi.donaciones.errors.LogisticaNoDisponibleException;

/**
 * CASO DE USO: "Comunicación con las instancias de Logística (failover)"
 *
 * Donaciones tiene una lista de instancias de Logística en orden de preferencia. Para pedir rutas prueba primero
 * con la última que armó rutas y después con el resto, salteando las apagadas o que no confirman. Para pedir el
 * progreso solo puede preguntarle a la instancia que armó las rutas (otra no las tendría).
 *
 * Integran (REALES): BrokerLogistica + InstanciasLogistica + RegistroInstanciasLogistica (archivo en un @TempDir)
 * + el JSON de verdad.  Mocks: RabbitTemplate y RabbitAdmin (o sea, RabbitMQ).
 */
class BrokerLogisticaIntegrationTest {

    private static final String EXCHANGE = "logistica.exchange";

    @TempDir
    Path carpeta;

    private RabbitTemplate rabbitTemplate;
    private RabbitAdmin rabbitAdmin;
    private LogisticaBrokerProperties props;
    private InstanciasLogistica instancias;
    private RegistroInstanciasLogistica registro;
    private BrokerLogistica broker;

    private final List<DonacionIndependienteLogisticaDTO> pedido = List.of(
            new DonacionIndependienteLogisticaDTO(UUID.randomUUID(), 4.0, 2.0, UUID.randomUUID(), UUID.randomUUID(), "entidad-1", null, null));

    @BeforeEach
    void setUp() {
        rabbitTemplate = mock(RabbitTemplate.class);
        rabbitAdmin = mock(RabbitAdmin.class);

        props = new LogisticaBrokerProperties();
        props.setExchange(EXCHANGE);
        props.setInstancias(new ArrayList<>(List.of("A", "B", "C")));
        props.setArchivoRegistro(carpeta.resolve("registro.txt").toString());
        props.setTimeoutConfirmacionMs(150);   // que los tests de timeout sean rápidos
        props.setTimeoutProgresoMs(500);

        instancias = new InstanciasLogistica(rabbitAdmin, props);
        registro = new RegistroInstanciasLogistica(props);
        broker = new BrokerLogistica(rabbitTemplate, instancias, registro, props);
    }

    // ------------------------------------------------------------------ helpers de RabbitMQ simulado

    /** La cola de rutas de la instancia tiene un consumidor => está "encendida". */
    private void encender(String... nombres) {
        for (String nombre : nombres) {
            QueueInformation cola = mock(QueueInformation.class);
            when(cola.getConsumerCount()).thenReturn(1);
            when(rabbitAdmin.getQueueInfo(NombresRabbit.colaRutas(nombre))).thenReturn(cola);
        }
    }

    private void confirmarAck(String instancia) {
        doAnswer(inv -> {
            CorrelationData correlacion = inv.getArgument(3);
            correlacion.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(rabbitTemplate).send(eq(EXCHANGE), eq(NombresRabbit.routingKeyRutas(instancia)),
                any(Message.class), any(CorrelationData.class));
    }

    private void confirmarNack(String instancia) {
        doAnswer(inv -> {
            CorrelationData correlacion = inv.getArgument(3);
            correlacion.getFuture().complete(new CorrelationData.Confirm(false, "cola llena"));
            return null;
        }).when(rabbitTemplate).send(eq(EXCHANGE), eq(NombresRabbit.routingKeyRutas(instancia)),
                any(Message.class), any(CorrelationData.class));
    }

    /** RabbitMQ acepta el mensaje pero no lo puede rutear a ninguna cola (mandatory + return). */
    private void mensajeSinRutear(String instancia) {
        doAnswer(inv -> {
            Message mensaje = inv.getArgument(2);
            CorrelationData correlacion = inv.getArgument(3);
            correlacion.setReturned(new ReturnedMessage(mensaje, 312, "NO_ROUTE", EXCHANGE,
                    NombresRabbit.routingKeyRutas(instancia)));
            correlacion.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(rabbitTemplate).send(eq(EXCHANGE), eq(NombresRabbit.routingKeyRutas(instancia)),
                any(Message.class), any(CorrelationData.class));
    }

    private void publicacionFalla(String instancia) {
        doThrow(new AmqpException("conexión rechazada")).when(rabbitTemplate).send(eq(EXCHANGE),
                eq(NombresRabbit.routingKeyRutas(instancia)), any(Message.class), any(CorrelationData.class));
    }

    private void verificarQueNoSeEnvioA(String instancia) {
        verify(rabbitTemplate, never()).send(eq(EXCHANGE), eq(NombresRabbit.routingKeyRutas(instancia)),
                any(Message.class), any(CorrelationData.class));
    }

    private void respondeProgreso(String instancia, String json) {
        Message respuesta = new Message(json.getBytes(StandardCharsets.UTF_8), new MessageProperties());
        when(rabbitTemplate.sendAndReceive(eq(EXCHANGE), eq(NombresRabbit.routingKeyProgreso(instancia)),
                any(Message.class))).thenReturn(respuesta);
    }

    // ================================================================== enviarSolicitudDeRutas

    @Test
    @DisplayName("Rutas: la primera instancia encendida que confirma recibe el pedido y queda registrada")
    void primeraInstanciaAcepta() {
        encender("A", "B", "C");
        confirmarAck("A");

        String elegida = broker.enviarSolicitudDeRutas(pedido);

        assertEquals("A", elegida);
        assertEquals(Optional.of("A"), registro.ultima());
        verificarQueNoSeEnvioA("B");
        verificarQueNoSeEnvioA("C");
    }

    @Test
    @DisplayName("Rutas: si la preferida está apagada se usa la siguiente (y a la apagada ni se le envía)")
    void preferidaApagada() {
        encender("B", "C");
        confirmarAck("B");

        assertEquals("B", broker.enviarSolicitudDeRutas(pedido));

        verificarQueNoSeEnvioA("A");
        assertEquals(Optional.of("B"), registro.ultima());
    }

    @Test
    @DisplayName("Rutas: si la instancia rechaza el mensaje (nack) se prueba con la siguiente")
    void instanciaRechazaConNack() {
        encender("A", "B");
        confirmarNack("A");
        confirmarAck("B");

        assertEquals("B", broker.enviarSolicitudDeRutas(pedido));
        assertFalse(registro.tieneRutas("A"), "A rechazó el pedido, no debe quedar asociada a ninguna ruta");
    }

    @Test
    @DisplayName("Rutas: si RabbitMQ no puede rutear el mensaje (returned) se prueba con la siguiente")
    void mensajeDevuelto() {
        encender("A", "B");
        mensajeSinRutear("A");
        confirmarAck("B");

        assertEquals("B", broker.enviarSolicitudDeRutas(pedido));
        assertFalse(registro.tieneRutas("A"));
    }

    @Test
    @DisplayName("Rutas: si la instancia no confirma a tiempo (timeout) se prueba con la siguiente")
    void instanciaNoConfirma() {
        encender("A", "B");
        // A: no se stubbea nada => el future nunca se completa => TimeoutException a los 150 ms
        confirmarAck("B");

        assertEquals("B", broker.enviarSolicitudDeRutas(pedido));
        assertFalse(registro.tieneRutas("A"));
    }

    @Test
    @DisplayName("Rutas: si la publicación lanza una excepción de AMQP se prueba con la siguiente")
    void publicacionLanzaExcepcion() {
        encender("A", "B");
        publicacionFalla("A");
        confirmarAck("B");

        assertEquals("B", broker.enviarSolicitudDeRutas(pedido));
    }

    @Test
    @DisplayName("Rutas: tiene prioridad la última instancia que armó rutas, aunque no sea la primera de la lista")
    void prioridadALaUltimaUsada() {
        registro.registrar("C");
        encender("A", "B", "C");
        confirmarAck("A");
        confirmarAck("B");
        confirmarAck("C");

        assertEquals("C", broker.enviarSolicitudDeRutas(pedido));

        verificarQueNoSeEnvioA("A");
        verificarQueNoSeEnvioA("B");
    }

    @Test
    @DisplayName("Rutas: si la última usada está apagada se cae a las demás en orden de preferencia")
    void ultimaUsadaApagada() {
        registro.registrar("C");
        encender("A", "B");           // C apagada
        confirmarAck("A");
        confirmarAck("B");

        assertEquals("A", broker.enviarSolicitudDeRutas(pedido));
        assertEquals(Optional.of("A"), registro.ultima());
    }

    @Test
    @DisplayName("Rutas: si ninguna instancia puede -> LogisticaNoDisponibleException que detalla cada intento")
    void todasFallan() {
        encender("A", "B");           // C apagada
        confirmarNack("A");
        publicacionFalla("B");

        LogisticaNoDisponibleException e = assertThrows(LogisticaNoDisponibleException.class,
                () -> broker.enviarSolicitudDeRutas(pedido));

        assertTrue(e.getMessage().contains("A ->"), e.getMessage());
        assertTrue(e.getMessage().contains("B ->"), e.getMessage());
        assertTrue(e.getMessage().contains("C -> apagada"), e.getMessage());
        assertTrue(registro.ultima().isEmpty(), "No debe registrarse ninguna instancia si nadie aceptó");
    }

    @Test
    @DisplayName("Rutas: sin instancias configuradas -> LogisticaNoDisponibleException")
    void sinInstanciasConfiguradas() {
        instancias.quitar("A");
        instancias.quitar("B");
        instancias.quitar("C");

        assertThrows(LogisticaNoDisponibleException.class, () -> broker.enviarSolicitudDeRutas(pedido));
    }

    @Test
    @DisplayName("Rutas: si no se puede consultar a RabbitMQ (admin) -> LogisticaNoDisponibleException")
    void rabbitInaccesible() {
        when(rabbitAdmin.getQueueInfo(anyString())).thenThrow(new AmqpException("sin conexión"));

        assertThrows(LogisticaNoDisponibleException.class, () -> broker.enviarSolicitudDeRutas(pedido));
    }

    @Test
    @DisplayName("Rutas: la instancia que aceptó se recuerda aunque se reinicie la aplicación (archivo de registro)")
    void registroSobreviveAlReinicio() {
        encender("B");
        confirmarAck("B");
        broker.enviarSolicitudDeRutas(pedido);

        RegistroInstanciasLogistica despuesDelReinicio = new RegistroInstanciasLogistica(props);

        assertEquals(Optional.of("B"), despuesDelReinicio.ultima());
    }

    // ================================================================== obtenerProgreso

    @Test
    @DisplayName("Progreso: si ninguna instancia armó rutas no se pregunta nada y devuelve lista vacía")
    void progresoSinRutas() {
        assertTrue(broker.obtenerProgreso().isEmpty());

        verify(rabbitTemplate, never()).sendAndReceive(anyString(), anyString(), any(Message.class));
    }

    @Test
    @DisplayName("Progreso: la instancia con rutas responde y se leen sus notificaciones")
    void progresoOk() {
        UUID donacion = UUID.randomUUID();
        registro.registrar("A");
        encender("A");
        respondeProgreso("A", "[{\"tipoNotificacion\":\"ENTREGA_EXITOSA\",\"donacionesIndependientes\":[\""
                + donacion + "\"],\"camion\":\"AB123CD\",\"campoDesconocido\":1}]");

        List<NotificacionLogisticaDTO> progreso = broker.obtenerProgreso();

        assertEquals(1, progreso.size());
        assertEquals(TipoNotificacion.ENTREGA_EXITOSA, progreso.get(0).getTipoNotificacion());
        assertEquals(List.of(donacion), progreso.get(0).getDonacionesIndependientes());
        assertEquals("AB123CD", progreso.get(0).getCamion());
    }

    @Test
    @DisplayName("Progreso: la instancia con rutas está apagada -> LogisticaNoDisponibleException (no se le pregunta a otra)")
    void progresoInstanciaApagada() {
        registro.registrar("A");
        encender("B");                // hay otra encendida, pero no es la que armó las rutas

        assertThrows(LogisticaNoDisponibleException.class, () -> broker.obtenerProgreso());

        verify(rabbitTemplate, never()).sendAndReceive(anyString(), anyString(), any(Message.class));
    }

    @Test
    @DisplayName("Progreso: la instancia no responde (timeout) -> LogisticaNoDisponibleException")
    void progresoSinRespuesta() {
        registro.registrar("A");
        encender("A");
        when(rabbitTemplate.sendAndReceive(anyString(), anyString(), any(Message.class))).thenReturn(null);

        assertThrows(LogisticaNoDisponibleException.class, () -> broker.obtenerProgreso());
    }

    @Test
    @DisplayName("Progreso: la respuesta no es un JSON válido -> LogisticaNoDisponibleException")
    void progresoJsonInvalido() {
        registro.registrar("A");
        encender("A");
        respondeProgreso("A", "esto no es json");

        assertThrows(LogisticaNoDisponibleException.class, () -> broker.obtenerProgreso());
    }

    @Test
    @DisplayName("Progreso: falla RabbitMQ al preguntar -> LogisticaNoDisponibleException")
    void progresoErrorDeRabbit() {
        registro.registrar("A");
        encender("A");
        when(rabbitTemplate.sendAndReceive(anyString(), anyString(), any(Message.class)))
                .thenThrow(new AmqpException("conexión perdida"));

        assertThrows(LogisticaNoDisponibleException.class, () -> broker.obtenerProgreso());
    }

    @Test
    @DisplayName("Progreso: con dos instancias con rutas, si una está caída igual se devuelve el progreso de la otra")
    void progresoParcial() {
        registro.registrar("A");      // A armó rutas, pero ahora está apagada
        registro.registrar("B");
        encender("B");
        respondeProgreso("B", "[{\"tipoNotificacion\":\"INICIO_RUTA\",\"donacionesIndependientes\":[]}]");

        List<NotificacionLogisticaDTO> progreso = broker.obtenerProgreso();

        assertEquals(1, progreso.size());
        assertEquals(TipoNotificacion.INICIO_RUTA, progreso.get(0).getTipoNotificacion());
    }
}
