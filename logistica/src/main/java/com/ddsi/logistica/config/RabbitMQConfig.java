package com.ddsi.logistica.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;


@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "logistica.exchange";

    public static final String COLA_RUTAS = "logistica.rutas.solicitar.${logistica.instancia.id}.queue";
    public static final String ROUTING_KEY_RUTAS = "logistica.rutas.solicitar.${logistica.instancia.id}";

    public static final String COLA_PROGRESO = "logistica.progreso.solicitar.${logistica.instancia.id}.queue";
    public static final String ROUTING_KEY_PROGRESO = "logistica.progreso.solicitar.${logistica.instancia.id}";

    @Bean
    public DirectExchange logisticaExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue rutasSolicitarQueue(Environment env) {
        return QueueBuilder.durable(env.resolveRequiredPlaceholders(COLA_RUTAS)).build();
    }

    @Bean
    public Binding rutasSolicitarBinding(Queue rutasSolicitarQueue, DirectExchange logisticaExchange, Environment env) {
        return BindingBuilder.bind(rutasSolicitarQueue).to(logisticaExchange).with(env.resolveRequiredPlaceholders(ROUTING_KEY_RUTAS));
    }

    @Bean
    public Queue progresoSolicitarQueue(Environment env) {
        return QueueBuilder.durable(env.resolveRequiredPlaceholders(COLA_PROGRESO)).build();
    }

    @Bean
    public Binding progresoSolicitarBinding(Queue progresoSolicitarQueue, DirectExchange logisticaExchange, Environment env) {
        return BindingBuilder.bind(progresoSolicitarQueue).to(logisticaExchange).with(env.resolveRequiredPlaceholders(ROUTING_KEY_PROGRESO));
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
