package com.ddsi.logistica.listeners;

import java.util.List;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.ddsi.logistica.config.RabbitMQConfig;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.service.GestorRuta;


@Component
public class RutasListener {

    private final GestorRuta gestorRuta;
    private final String instanciaId;

    public RutasListener(GestorRuta gestorRuta, @Value("${logistica.instancia.id}") String instanciaId) {
        this.gestorRuta = gestorRuta;
        this.instanciaId = instanciaId;
    }

    @RabbitListener(queues = RabbitMQConfig.COLA_RUTAS)
    public void solicitarRutas(List<DonacionIndependienteDTO> donacionesDTO) {
        System.out.println("[rutas] "+ instanciaId +": pedido de rutas recibido del broker con "+ donacionesDTO.size() +" donaciones");

        gestorRuta.crearRutas(donacionesDTO);
    }
}
