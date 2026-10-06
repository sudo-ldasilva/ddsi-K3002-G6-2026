package com.ddsi.donaciones.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

import java.util.List;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.NotificacionRequestDTO;

@Service
public class NotificacionDispatcherService {

    private final RestClient restClient;

    @Value("${servicios.notificaciones.direccion}")
    private String direccionBase;

    private String direccion;

    public NotificacionDispatcherService() {
        this.restClient = RestClient.builder().build();
        this.direccion = direccionBase + "/notificaciones";
    }

    public void notificar(List<Contacto> contactos, String mensaje) {
        NotificacionRequestDTO request = new NotificacionRequestDTO(
            contactos,
            mensaje
        );

        restClient
                .post()
                .uri(direccion)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}
