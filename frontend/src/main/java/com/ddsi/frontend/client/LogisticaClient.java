package com.ddsi.frontend.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Cliente HTTP del servicio de logística (flota de camiones).
 * URL base: servicios.logistica.direccion (variable de entorno SERVICIOS_LOGISTICA_DIRECCION).
 */
@Component
public class LogisticaClient {

    /** Camión tal como lo devuelve GET /camiones. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CamionApi {
        public String patente;
        public double capacidadVolumen;
        public double capacidadCarga;
        public double altura;
        public boolean disponible;
        public boolean activo;
    }

    private final RestClient restClient;

    public LogisticaClient(@Value("${servicios.logistica.direccion}") String direccion,
                           @Value("${servicios.logistica.timeout:3s}") Duration timeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);
        this.restClient = RestClient.builder().baseUrl(direccion).requestFactory(requestFactory).build();
    }

    public List<CamionApi> camiones() {
        List<CamionApi> camiones = restClient.get().uri("/camiones").retrieve()
                .body(new ParameterizedTypeReference<List<CamionApi>>() {});
        return camiones == null ? List.of() : camiones.stream().filter(c -> c != null && c.activo).toList();
    }

    public void agregar(Map<String, Object> camion) {
        restClient.post().uri("/camiones").body(camion).retrieve().toBodilessEntity();
    }

    public void actualizar(String patente, Map<String, Object> camion) {
        restClient.put().uri("/camiones/{patente}", patente).body(camion).retrieve().toBodilessEntity();
    }

    public void darDeBaja(String patente) {
        restClient.delete().uri("/camiones/{patente}", patente).retrieve().toBodilessEntity();
    }
}
