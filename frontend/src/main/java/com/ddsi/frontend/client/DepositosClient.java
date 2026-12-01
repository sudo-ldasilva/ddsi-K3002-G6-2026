package com.ddsi.frontend.client;

import com.ddsi.frontend.model.Deposito;
import com.ddsi.frontend.security.SesionFrontend;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Cliente del endpoint que lista los depósitos.
 * TODO: completar servicios.depositos.endpoint (variable de entorno SERVICIOS_DEPOSITOS_ENDPOINT)
 * con la URL completa del endpoint, por ejemplo http://localhost:8080/depositos.
 * Mientras esté vacío se muestran depósitos de ejemplo.
 * Formato esperado de la respuesta: lista de {@link Deposito}.
 */
@Component
public class DepositosClient {

    private final String endpoint;
    private final RestClient restClient;

    public DepositosClient(@Value("${servicios.depositos.endpoint:}") String endpoint,
                           @Value("${servicios.depositos.timeout:3s}") Duration timeout,
                           SesionFrontend sesiones) {
        this.endpoint = endpoint;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);
        this.restClient = RestClient.builder().requestFactory(requestFactory).requestInterceptor(sesiones).build();
    }

    public boolean estaConfigurado() {
        return endpoint != null && !endpoint.isBlank();
    }

    public List<Deposito> depositos() {
        List<Deposito> depositos = restClient.get().uri(endpoint).retrieve()
                .body(new ParameterizedTypeReference<List<Deposito>>() {});
        return depositos == null ? List.of() : depositos.stream().filter(Objects::nonNull).toList();
    }
}
