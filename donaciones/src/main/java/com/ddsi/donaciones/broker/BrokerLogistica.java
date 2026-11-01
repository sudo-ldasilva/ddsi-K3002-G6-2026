package com.ddsi.donaciones.broker;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.stereotype.Service;

import com.ddsi.donaciones.dto.DonacionIndependienteLogisticaDTO;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import com.ddsi.donaciones.errors.LogisticaNoDisponibleException;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;


@Service
public class BrokerLogistica {

    private final RabbitTemplate rabbitTemplate;
    private final InstanciasLogistica instancias;
    private final RegistroInstanciasLogistica registro;
    private final String exchange;
    private final int timeoutConfirmacionMs;
    private final int timeoutProgresoMs;

    private final JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
    private final JsonMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    public BrokerLogistica(RabbitTemplate rabbitTemplate, InstanciasLogistica instancias, RegistroInstanciasLogistica registro, LogisticaBrokerProperties props) {
        this.rabbitTemplate = rabbitTemplate;
        this.instancias = instancias;
        this.registro = registro;
        this.exchange = props.getExchange();
        this.timeoutConfirmacionMs = props.getTimeoutConfirmacionMs();
        this.timeoutProgresoMs = props.getTimeoutProgresoMs();

        this.rabbitTemplate.setMandatory(true);
        this.rabbitTemplate.setReplyTimeout(this.timeoutProgresoMs);
        this.rabbitTemplate.setReturnsCallback(devuelto -> System.out.println(
                "[broker-logistica] RabbitMQ devolvió un mensaje sin rutear: " + devuelto.getReplyText() + " (exchange='" + devuelto.getExchange() + "', routingKey='" + devuelto.getRoutingKey() + "')"));
    }

    public String enviarSolicitudDeRutas(List<DonacionIndependienteLogisticaDTO> donaciones) {
        MessageProperties propiedades = new MessageProperties();
        propiedades.setMessageId(UUID.randomUUID().toString());
        Message mensaje = converter.toMessage(donaciones, propiedades);
        String idMensaje = propiedades.getMessageId();

        List<String> fallos = new ArrayList<>();
        for (String instancia : candidatasParaRutas()) {
            if (!instancias.estaEncendida(instancia)) {
                fallos.add(instancia + " -> apagada");
                continue;
            }

            try {
                publicarConConfirmacion(instancia, idMensaje, mensaje);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new LogisticaNoDisponibleException("Se interrumpió el envío del pedido de rutas", e);
            } catch (Exception e) {
                String motivo = motivo(e);
                System.out.println("[broker-logistica] " + instancia + " no pudo recibir el pedido (" + motivo + "), se prueba con la siguiente");
                fallos.add(instancia + " -> " + motivo);
                continue;
            }

            registro.registrar(instancia);
            System.out.println("[broker-logistica] Pedido de rutas " + idMensaje + " aceptado por " + instancia);
            return instancia;
        }

        throw new LogisticaNoDisponibleException(
                "Ninguna instancia de logística pudo recibir el pedido de rutas. Intentos: " + String.join(" | ", fallos));
    }

    public List<NotificacionLogisticaDTO> obtenerProgreso() {
        List<String> conRutas = registro.conRutas();

        if (conRutas.isEmpty()) {
            return List.of();
        }

        List<NotificacionLogisticaDTO> notificaciones = new ArrayList<>();
        List<String> fallos = new ArrayList<>();
        boolean algunaRespondio = false;

        for (String instancia : conRutas) {
            if (!instancias.estaEncendida(instancia)) {
                System.out.println("[broker-logistica] " + instancia + " tiene rutas pero está apagada, su progreso se pide cuando vuelva a estar encendida");
                fallos.add(instancia + " -> apagada");
                continue;
            }

            try {
                notificaciones.addAll(pedirProgreso(instancia));
                algunaRespondio = true;
            } catch (LogisticaNoDisponibleException e) {
                fallos.add(instancia + " -> " + e.getMessage());
            }
        }

        if (!algunaRespondio) {
            throw new LogisticaNoDisponibleException("Ninguna de las instancias que armaron las rutas pudo dar el progreso (no se le pide a otra porque no tendría esas rutas). Intentos: "+ String.join(" | ", fallos));
        }

        return notificaciones;
    }

    private List<NotificacionLogisticaDTO> pedirProgreso(String instancia) {
        MessageProperties propiedades = new MessageProperties();
        propiedades.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        propiedades.setMessageId(UUID.randomUUID().toString());
        propiedades.setExpiration(String.valueOf(timeoutProgresoMs));
        Message pedido = new Message("{}".getBytes(StandardCharsets.UTF_8), propiedades);

        Message respuesta;
        try {
            respuesta = rabbitTemplate.sendAndReceive(exchange, NombresRabbit.routingKeyProgreso(instancia), pedido);
        } catch (AmqpException e) {
            throw new LogisticaNoDisponibleException("No se pudo pedir el progreso a " + instancia + ": " + motivo(e), e);
        }

        if (respuesta == null) {
            throw new LogisticaNoDisponibleException(instancia + " no respondió el pedido de progreso en " + timeoutProgresoMs + " ms");
        }

        NotificacionLogisticaDTO[] recibidas;
        try {
            System.out.println("[broker-logistica] JSON crudo de " + instancia + ": " + new String(respuesta.getBody(), StandardCharsets.UTF_8));
            recibidas = mapper.readValue(respuesta.getBody(), NotificacionLogisticaDTO[].class);
        } catch (RuntimeException e) {
            throw new LogisticaNoDisponibleException("La respuesta de progreso de " + instancia + " no se pudo leer: " + e.getMessage(), e);
        }

        System.out.println("[broker-logistica] Progreso obtenido de " + instancia + ": " + recibidas.length + " notificaciones");
        return List.of(recibidas);
    }

    private List<String> candidatasParaRutas() {
        LinkedHashSet<String> candidatas = new LinkedHashSet<>();
        registro.ultima().ifPresent(candidatas::add);
        candidatas.addAll(instancias.todas());
        return new ArrayList<>(candidatas);
    }

    private void publicarConConfirmacion(String instancia, String idMensaje, Message mensaje) throws Exception {
        CorrelationData correlacion = new CorrelationData(idMensaje);
        rabbitTemplate.send(exchange, NombresRabbit.routingKeyRutas(instancia), mensaje, correlacion);

        CorrelationData.Confirm confirmacion = correlacion.getFuture().get(timeoutConfirmacionMs, TimeUnit.MILLISECONDS);

        if (!confirmacion.isAck()) {
            throw new IllegalStateException("RabbitMQ rechazó el mensaje (nack): " + confirmacion.getReason());
        }
        if (correlacion.getReturned() != null) {
            throw new IllegalStateException("RabbitMQ no pudo rutear el mensaje a ninguna cola (" + correlacion.getReturned().getReplyText() + ")");
        }
    }

    private static String motivo(Exception e) {
        Throwable causa = e;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }
        String detalle = causa.getMessage();
        return causa.getClass().getSimpleName() + (detalle != null ? ": " + detalle : "");
    }
}
