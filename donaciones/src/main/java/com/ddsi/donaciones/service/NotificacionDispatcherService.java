package com.ddsi.donaciones.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.NotificacionRequestDTO;

@Service
public class NotificacionDispatcherService {

    private final RestClient restClient;
    private static final String URL_NOTIFICACIONES = "http://localhost:8081/notificaciones";

    public NotificacionDispatcherService() {
        this.restClient = RestClient.builder().build();
    }

    public void notificar(List<Contacto> contactos, String mensaje) {
        NotificacionRequestDTO request = new NotificacionRequestDTO(
            contactos,
            mensaje
        );

        restClient
                .post()
                .uri(URL_NOTIFICACIONES)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}
