package com.ddsi.donaciones.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import com.ddsi.donaciones.errors.DireccionNoUbicadaException;
import com.ddsi.donaciones.errors.GeolocalizadorCaidoException;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.dto.PosicionDTO;

import java.util.ArrayList;

public class GeolocalizadorService {

    private final RestClient restClient;

    public GeolocalizadorService() {
        this.restClient = RestClient.builder().baseUrl("https://nominatim.openstreetmap.org").build();
    }

    public void geolocalizarDirecciones(ArrayList<Direccion> direcciones) {
        for (Direccion direccion : direcciones) {
            this.geolocalizarDireccion(direccion);
        }
    }

    public void geolocalizarDireccion(Direccion direccion) {
        try {
            ArrayList<PosicionDTO> res = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", direccion.getDireccionCompleta())
                            .queryParam("format", "jsonv2")
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<ArrayList<PosicionDTO>>() {});

            if (res.size() == 0) throw new DireccionNoUbicadaException();
            direccion.setLongitud(res.getFirst().getLon());
            direccion.setLatitud(res.getFirst().getLat());
        } catch (DireccionNoUbicadaException e) {
            throw e;
        } catch (Exception e) {
            throw new GeolocalizadorCaidoException();
        }
    }
}
