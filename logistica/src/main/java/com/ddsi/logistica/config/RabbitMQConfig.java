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


@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "logistica.exchange";
    public static final String QUEUE = "logistica.rutas.solicitar.queue";
    public static final String ROUTING_KEY = "logistica.rutas.solicitar";

    @Bean
    public DirectExchange logisticaExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue rutasSolicitarQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding rutasSolicitarBinding(Queue rutasSolicitarQueue, DirectExchange logisticaExchange) {
        return BindingBuilder.bind(rutasSolicitarQueue).to(logisticaExchange).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
