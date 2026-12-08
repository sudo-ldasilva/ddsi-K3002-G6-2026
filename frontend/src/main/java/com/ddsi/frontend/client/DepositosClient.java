package com.ddsi.frontend.client;

import com.ddsi.frontend.security.SesionFrontend;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Cliente de GET /direcciones/depositos del servicio de donaciones (DireccionController):
 * las direcciones de los depósitos donde se reciben donaciones en persona.
 * URL base: servicios.donaciones.direccion (variable de entorno SERVICIOS_DONACIONES_DIRECCION).
 */
@Component
public class DepositosClient {

    /**
     * Respuesta del servicio de donaciones (DireccionResponseDTO). No trae nombre ni coordenadas:
     * latitud y longitud quedan en null hasta que el servicio las envíe.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DireccionDeposito(UUID uuid, String callePrincipal, String calleEntre1, String calleEntre2,
                                    String altura, String nroDepartamento, Long ciudadId,
                                    Double latitud, Double longitud) {
    }

    private final RestClient restClient;

    public DepositosClient(@Value("${servicios.donaciones.direccion}") String direccion,
                           @Value("${servicios.depositos.timeout:3s}") Duration timeout,
                           SesionFrontend sesiones) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);
        this.restClient = RestClient.builder().baseUrl(direccion).requestFactory(requestFactory)
                .requestInterceptor(sesiones).build();
    }

    public List<DireccionDeposito> depositos() {
        List<DireccionDeposito> depositos = restClient.get().uri("/direcciones/depositos").retrieve()
                .body(new ParameterizedTypeReference<List<DireccionDeposito>>() {});
        return depositos == null ? List.of() : depositos.stream().filter(Objects::nonNull).toList();
    }
}
