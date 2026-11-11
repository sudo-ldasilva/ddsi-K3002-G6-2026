package com.ddsi.incentivos.services;

import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.dto.NotificacionRequestDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.UUID;

@Service
public class NotificacionDispatcherService {

    private final RestClient restClient;

    @Value("${servicios.notificaciones.direccion}")
    private String direccionBase;

    public NotificacionDispatcherService() {
        this.restClient = RestClient.builder().build();
    }

    public void notificar(List<Contacto> contactos, String mensaje, UUID destinatario) {
        NotificacionRequestDTO request = new NotificacionRequestDTO(
                contactos,
                mensaje,
                destinatario
        );

        restClient
                .post()
                .uri(direccionBase + "/notificaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}
