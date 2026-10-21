package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.DonacionesPorMailDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

import java.util.UUID;

@Service
public class IncentivosService {

    private final RestClient restClient;

    @Value("${servicios.incentivos.direccion}")
    private String direccionBase;

    public IncentivosService() {
        this.restClient = RestClient.builder().build();
    }

    public void enviarDonaciones(DonacionesPorMailDTO dto) {
        String endpoint = this.direccionBase + "donantes/actualizarProgreso";

        restClient.put()
                .uri(endpoint)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void marcarEntregada(UUID uuid) {
        String endpoint = this.direccionBase + "donaciones/entregada/" + uuid;

        restClient.patch().uri(endpoint).retrieve().toBodilessEntity();
    }
}