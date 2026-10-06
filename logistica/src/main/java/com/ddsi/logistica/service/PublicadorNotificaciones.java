package com.ddsi.logistica.service;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.ddsi.logistica.config.RabbitMQConfig;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.dto.NotificacionLogisticaDTO;


@Service
public class PublicadorNotificaciones {

    private final RabbitTemplate rabbitTemplate;

    public PublicadorNotificaciones(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicar(Notificacion n) {
        NotificacionLogisticaDTO dto = new NotificacionLogisticaDTO(
                n.getTipoNotificacion(),
                n.getDonacionesIndependientes(),
                n.getEntidadBeneficiaria(),
                n.getMapa(),
                n.getCamion(),
                n.getFechaHora(),
                n.getJustificacion());

        String routingKey = RabbitMQConfig.NOTIFICACIONES_ROUTING_KEY_PREFIX + n.getTipoNotificacion().name().toLowerCase();

        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFICACIONES_EXCHANGE, routingKey, dto, mensaje -> {
                mensaje.getMessageProperties().setMessageId(n.getUUID().toString());
                return mensaje;
            });
            System.out.println("[notificaciones] Publicada "+ n.getTipoNotificacion() +" ("+ n.getUUID() +") en el broker");
        } catch (AmqpException e) {
            System.out.println("[notificaciones] No se pudo publicar "+ n.getTipoNotificacion() +" ("+ n.getUUID() +") en el broker"+ e.getMessage());
        }
    }
}
