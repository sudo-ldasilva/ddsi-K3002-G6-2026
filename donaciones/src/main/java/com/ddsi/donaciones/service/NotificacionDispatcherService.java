package com.ddsi.donaciones.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.NotificacionRequestDTO;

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

    /** Elimina las notificaciones históricas enviadas a los contactos indicados. */
    public void eliminarDatosContactos(Collection<String> direcciones) {
        if (direcciones == null || direcciones.isEmpty()) return;
        restClient
                .delete()
                .uri(uriBuilder -> uriBuilder.path("/notificaciones/datos")
                        .queryParam("contacto", direcciones.toArray())
                        .build())
                .retrieve()
                .toBodilessEntity();
    }
}
