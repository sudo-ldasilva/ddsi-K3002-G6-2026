package com.ddsi.logistica.service;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.dto.DireccionDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;

public class GeolocalizadorService {

    private final RestClient restClient;

    public GeolocalizadorService() {
        this.restClient = RestClient.builder().baseUrl("https://nominatim.openstreetmap.org").build();
    }

    public void geolocalizarDirecciones(ArrayList<Direccion> direcciones) {
        for (Direccion direccion : direcciones) {
            ArrayList<DireccionDTO> res = restClient.get().
                    uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", direccion.getDireccionCompleta())
                            .queryParam("format", "jsonv2")
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<ArrayList<DireccionDTO>>() {});
            direccion.setLongitud(res.getFirst().getLon());
            direccion.setLatitud(res.getFirst().getLat());
        }
    }
}
