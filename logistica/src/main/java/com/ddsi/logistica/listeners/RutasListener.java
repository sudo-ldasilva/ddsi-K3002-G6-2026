package com.ddsi.logistica.listeners;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.ddsi.logistica.config.RabbitMQConfig;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.service.GestorRuta;


@Component
public class RutasListener {

    private static final Logger log = LoggerFactory.getLogger(RutasListener.class);

    private final GestorRuta gestorRuta;
    private final Mapper mapper;

    public RutasListener(GestorRuta gestorRuta, Mapper mapper) {
        this.gestorRuta = gestorRuta;
        this.mapper = mapper;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void solicitarRutas(List<DonacionIndependienteDTO> donacionesDTO) {
        log.info("[rutas] Pedido de rutas recibido por RabbitMQ con {} donaciones", donacionesDTO.size());

        ArrayList<DonacionIndependiente> donaciones = donacionesDTO.stream()
                .map(d -> mapper.toEntity(d))
                .collect(Collectors.toCollection(ArrayList::new));

        gestorRuta.crearRutas(donaciones);
    }
}
