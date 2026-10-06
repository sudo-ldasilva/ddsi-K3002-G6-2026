package com.ddsi.donaciones.broker;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Service;

import com.ddsi.donaciones.dto.DonacionIndependienteLogisticaDTO;
import com.ddsi.donaciones.errors.LogisticaNoDisponibleException;


@Service
public class BrokerLogistica implements DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(BrokerLogistica.class);

    private final List<Destino> destinos = new ArrayList<>();
    private final int timeoutConfirmacionMs;
    private final JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();

    public BrokerLogistica(LogisticaBrokerProperties props) {
        this.timeoutConfirmacionMs = props.getTimeoutConfirmacionMs();

        List<LogisticaBrokerProperties.Broker> configurados = props.getBrokers();
        for (int i = 0; i < configurados.size(); i++) {
            LogisticaBrokerProperties.Broker config = configurados.get(i);
            if (config.getHost() == null || config.getHost().isBlank()) {
                System.out.printf("[broker-logistica] El broker %n no tiene 'host' configurado, se ignora", i);
                continue;
            }
            this.destinos.add(crearDestino(i, config, props));
        }

        if (this.destinos.isEmpty()) {
            System.out.println("[broker-logistica] No hay servicios de logística configurados (servicios.logistica.brokers)");
        } else {
            System.out.println("[broker-logistica] Servicios de logística, en orden de prueba: " + this.destinos);
        }
    }


    public String enviarSolicitudDeRutas(List<DonacionIndependienteLogisticaDTO> donaciones) {
        return publicar(donaciones);
    }

    private String publicar(Object payload) {
        if (destinos.isEmpty()) {
            throw new LogisticaNoDisponibleException("No hay servicios de logística configurados (servicios.logistica.brokers)");
        }

        // Se serializa UNA sola vez y antes del bucle: si esto falla es un problema nuestro (no del broker) y
        // probar con el siguiente servicio no lo arreglaría.
        MessageProperties propiedades = new MessageProperties();
        propiedades.setMessageId(UUID.randomUUID().toString());
        Message mensaje = converter.toMessage(payload, propiedades);

        // En el try intenta enviar el mensaje y en el catch lanza la excepción si es del tipo interrupción.
        // Ante cualquier problema, sea interrupción o no, se agrega a la lista de fallos con su motivo.

        List<String> fallos = new ArrayList<>();
        for (Destino destino : destinos) {
            try {
                enviarA(destino, mensaje);
                System.out.println("[broker-logistica] Mensaje "+ propiedades.getMessageId() +" aceptado por "+ destino);
                return destino.nombre();
            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    throw new LogisticaNoDisponibleException("Se interrumpió el envío de logística ", e);
                }
                String motivo = motivo(e);
                System.out.println("[broker-logistica] "+ destino +" no disponible ("+ motivo +"), se prueba con el siguiente");
                fallos.add(destino + " -> " + motivo);
            }
        }

        throw new LogisticaNoDisponibleException(
                "Ningún servicio de logística pudo recibir el mensaje. Intentos: " + String.join(" | ", fallos));
    }


    private void enviarA(Destino destino, Message mensaje)
            throws InterruptedException, ExecutionException, TimeoutException {
        CorrelationData correlacion = new CorrelationData(mensaje.getMessageProperties().getMessageId());

        // Acá es donde se abre la conexión (si no estaba abierta): AmqpConnectException si no se puede.
        destino.template().send(destino.exchange(), destino.routingKey(), mensaje, correlacion);

        CorrelationData.Confirm confirmacion =
                correlacion.getFuture().get(timeoutConfirmacionMs, TimeUnit.MILLISECONDS);

        if (!confirmacion.isAck()) {
            throw new IllegalStateException("el broker rechazó el mensaje (nack): " + confirmacion.getReason());
        }
        if (correlacion.getReturned() != null) {
            throw new IllegalStateException("el broker no pudo rutear el mensaje a ninguna cola ("+ correlacion.getReturned().getReplyText() +")");
        }
    }

    private Destino crearDestino(int indice, LogisticaBrokerProperties.Broker config, LogisticaBrokerProperties props) {
        String nombre = (config.getNombre() == null || config.getNombre().isBlank())
                ? "logistica-" + (indice + 1)
                : config.getNombre();
        String exchange = config.getExchange() != null ? config.getExchange() : props.getExchange();
        String routingKey = config.getRoutingKey() != null ? config.getRoutingKey() : props.getRoutingKey();

        CachingConnectionFactory factory = new CachingConnectionFactory(config.getHost(), config.getPort());
        factory.setUsername(config.getUsername());
        factory.setPassword(config.getPassword());
        factory.setVirtualHost(config.getVirtualHost());
        // Sin esto el timeout por defecto es de decenas de segundos y probar varios servicios caídos tardaría una eternidad.
        factory.setConnectionTimeout(props.getTimeoutConexionMs());
        factory.getRabbitConnectionFactory().setHandshakeTimeout(props.getTimeoutConexionMs());
        // Confirmaciones y devoluciones del broker, para saber si el mensaje realmente llegó a una cola.
        factory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        factory.setPublisherReturns(true);

        RabbitTemplate template = new RabbitTemplate(factory);
        template.setMandatory(true);
        template.setReturnsCallback(devuelto -> System.out.println(
                "[broker-logistica] "+ nombre +" devolvió el mensaje sin rutear: "+ devuelto.getReplyText() +" (exchange='"+ devuelto.getExchange() +"', routingKey='"+ devuelto.getRoutingKey() +"')"));

        return new Destino(nombre, config.getHost(), config.getPort(), exchange, routingKey, factory, template);
    }

    private static String motivo(Exception e) {
        Throwable causa = e;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }
        String detalle = causa.getMessage();
        return causa.getClass().getSimpleName() + (detalle != null ? ": " + detalle : "");
    }

    @Override
    public void destroy() {
        destinos.forEach(d -> d.factory().destroy());
    }

    private record Destino(String nombre, String host, int puerto, String exchange, String routingKey,
                           CachingConnectionFactory factory, RabbitTemplate template) {
        @Override
        public String toString() {
            return nombre + " (" + host + ":" + puerto + ")";
        }
    }
}
