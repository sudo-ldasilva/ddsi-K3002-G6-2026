package com.ddsi.donaciones.service;

import com.ddsi.donaciones.dto.DonacionesPorMailDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

@Service
public class IncentivosService {

    private final RestClient restClient;

    @Value("${servicios.incentivos.direccion}")
    private String direccionBase;

    public IncentivosService() {
        this.restClient = RestClient.builder().build();
    }

    public void actualizarProgreso(DonacionesPorMailDTO dto) {
        String endpoint = this.direccionBase + "donantes/actualizarProgreso";

        restClient.put()
                .uri(endpoint)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }
}