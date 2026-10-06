package com.ddsi.donaciones.broker;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.Connection;
import org.springframework.amqp.rabbit.connection.ConnectionListener;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import com.ddsi.donaciones.service.GestorDonaciones;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;


@Component
public class SuscriptorNotificacionesLogistica implements DisposableBean {

    private final GestorDonaciones gestorDonaciones;
    private final JsonMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private final List<CachingConnectionFactory> factories = new ArrayList<>();
    private final Map<String, SimpleMessageListenerContainer> contenedores = new LinkedHashMap<>();

    public SuscriptorNotificacionesLogistica(GestorDonaciones gestorDonaciones, LogisticaBrokerProperties props) {
        this.gestorDonaciones = gestorDonaciones;

        List<LogisticaBrokerProperties.Broker> brokers = props.getBrokers();
        for (int i = 0; i < brokers.size(); i++) {
            LogisticaBrokerProperties.Broker config = brokers.get(i);
            if (config.getHost() == null || config.getHost().isBlank()) continue;

            String nombre = (config.getNombre() == null || config.getNombre().isBlank()) ? "logistica-" + (i + 1) : config.getNombre();
            contenedores.put(nombre, crearContenedor(nombre, config, props));
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void iniciar() {
        contenedores.forEach((nombre, contenedor) -> {
            try {
                contenedor.start();
            } catch (Exception e) {
                System.out.println("[suscriptor-logistica] No se pudo iniciar "+ nombre +": "+ e.getMessage());
            }
        });
    }

    private SimpleMessageListenerContainer crearContenedor(String nombre, LogisticaBrokerProperties.Broker config, LogisticaBrokerProperties props) {
        CachingConnectionFactory factory = new CachingConnectionFactory(config.getHost(), config.getPort());
        factory.setUsername(config.getUsername());
        factory.setPassword(config.getPassword());
        factory.setVirtualHost(config.getVirtualHost());
        factory.setConnectionTimeout(props.getTimeoutConexionMs());
        factories.add(factory);

        String dlq = props.getNotificacionesQueue() + ".dlq";
        TopicExchange exchange = new TopicExchange(props.getNotificacionesExchange(), true, false);
        Queue cola = QueueBuilder.durable(props.getNotificacionesQueue()).deadLetterExchange("").deadLetterRoutingKey(dlq).build();
        Queue colaMuertos = QueueBuilder.durable(dlq).build();
        Binding binding = BindingBuilder.bind(cola).to(exchange).with(props.getNotificacionesRoutingKey());

        RabbitAdmin admin = new RabbitAdmin(factory);
        factory.addConnectionListener(connection -> {
            try {
                admin.declareExchange(exchange);
                admin.declareQueue(colaMuertos);
                admin.declareQueue(cola);
                admin.declareBinding(binding);
                System.out.println("[suscriptor-logistica] "+ nombre +": suscripto a '"+ exchange.getName() +"' ("+ binding.getRoutingKey() +") con la cola '"+ cola.getName() +"'");
            } catch (Exception e) {
                System.out.println("[suscriptor-logistica] " + nombre + ": no se pudo declarar la cola" + e.getMessage());
            }
        });

        SimpleMessageListenerContainer contenedor = new SimpleMessageListenerContainer(factory);
        contenedor.setBeanName("suscriptor-" + nombre);
        contenedor.setQueueNames(cola.getName());
        contenedor.setAcknowledgeMode(AcknowledgeMode.AUTO);
        contenedor.setDefaultRequeueRejected(false);
        contenedor.setMissingQueuesFatal(false);
        contenedor.setPossibleAuthenticationFailureFatal(false);
        contenedor.setRecoveryInterval(5000);
        contenedor.setAutoStartup(false);
        contenedor.setMessageListener((org.springframework.amqp.core.MessageListener) mensaje -> procesar(nombre, mensaje));
        contenedor.afterPropertiesSet();
        return contenedor;
    }

    private void procesar(String broker, Message mensaje) {
        NotificacionLogisticaDTO notificacion;
        try {
            notificacion = mapper.readValue(mensaje.getBody(), NotificacionLogisticaDTO.class);
        } catch (RuntimeException e) {
            // esta excepción es una clase de Spring AMQP
            throw new AmqpRejectAndDontRequeueException("Mensaje de logística ilegible", e);
        }

        System.out.println("[suscriptor-logistica] "+ broker +": recibida "+ notificacion.getTipoNotificacion() +" con "+ (notificacion.getDonacionesIndependientes() == null ? 0 : notificacion.getDonacionesIndependientes().size()) +" donaciones");

        gestorDonaciones.procesarNotificacion(notificacion);
    }

    @Override
    public void destroy() {
        contenedores.values().forEach(SimpleMessageListenerContainer::stop);
        factories.forEach(CachingConnectionFactory::destroy);
    }
}
