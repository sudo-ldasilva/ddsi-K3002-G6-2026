package com.ddsi.logistica.listeners;

import com.ddsi.logistica.config.RabbitMQConfig;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.dto.NotificacionLogisticaDTO;
import com.ddsi.logistica.service.GestorRuta;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Component
public class ProgresoListener {

    private final GestorRuta gestorRuta;
    private final String instanciaId;

    public ProgresoListener(GestorRuta gestorRuta, @Value("${logistica.instancia.id}") String instanciaId) {
        this.gestorRuta = gestorRuta;
        this.instanciaId = instanciaId;
    }

    @RabbitListener(queues = RabbitMQConfig.COLA_PROGRESO)
    public List<NotificacionLogisticaDTO> obtenerProgreso(Message pedido) {
        ArrayList<NotificacionLogisticaDTO> progreso = gestorRuta.leerNotificaciones().stream()
                .map(this::toDTO)
                .collect(Collectors.toCollection(ArrayList::new));

        System.out.println("[progreso] "+ instanciaId +": el broker pidió el progreso, se responden "+ progreso.size() +" notificaciones");
        return progreso;
    }

    private NotificacionLogisticaDTO toDTO(Notificacion n) {
        return new NotificacionLogisticaDTO(
                n.getTipoNotificacion().toString(),
                n.getDonacionesIndependientes(),
                n.getEntidadBeneficiaria(),
                n.getMapa(),
                n.getCamion(),
                n.getFechaHora(),
                n.getJustificacion(),
                n.getFotos());
    }
}
