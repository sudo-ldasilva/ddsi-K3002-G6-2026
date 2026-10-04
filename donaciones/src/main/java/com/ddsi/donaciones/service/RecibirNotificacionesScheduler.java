package com.ddsi.donaciones.service;

import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;

//TODO ponerle el @Service
public class RecibirNotificacionesScheduler {

    private final GestorDonaciones gestorDonaciones;

    private final RestClient restClient;
    private static final String URL_NOTIFICACIONES = "http://localhost:8083/notificaciones";

    @Autowired
    RecibirNotificacionesScheduler(GestorDonaciones gestorDonaciones) {
        this.restClient = RestClient.builder().build();
        this.gestorDonaciones = gestorDonaciones;
    }

    @Scheduled(cron = "0 */1 * * * *")
    public void recibirNotificaciones(){
        ArrayList<NotificacionLogisticaDTO> notificaciones = restClient
                .get()
                .uri(URL_NOTIFICACIONES)
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});

        if(notificaciones != null) notificaciones.forEach(gestorDonaciones::procesarNotificacion);
    }
}
