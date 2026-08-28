package com.ddsi.incentivos.services;

import com.ddsi.incentivos.domain.dto.N8nDto;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;

@Service
public class N8nService {

    private final RestClient restClient;
    private static final String URL_N8N = "http://localhost:5678/webhook/10973e82-bed5-4563-9f2f-b2b37f836b00";

    public N8nService() {
        // this.restClient = RestClient.builder().build();
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public void notificar(String nombreUsuario, String nombreInsignia, String descripcion) {
        // String json = """
        //     {
        //         "user": "%s",
        //         "badge": "%s",
        //         "description": "%s"
        //     }
        //     """.formatted(
        //         nombreUsuario,
        //         nombreInsignia,
        //         descripcion
        //     );
        //
        // try {
        //     System.out.println(">>> ENVIANDO HTTP");
        //
        //     HttpClient client = HttpClient.newBuilder()
        //             .version(HttpClient.Version.HTTP_1_1)
        //             .connectTimeout(java.time.Duration.ofSeconds(5))
        //             .build();
        //
        //     HttpRequest request = HttpRequest.newBuilder()
        //             .uri(URI.create(URL_N8N))
        //             .header("Content-Type", "application/json")
        //             .POST(HttpRequest.BodyPublishers.ofString(json))
        //             .build();
        //
        //     HttpResponse<String> response = client.send(
        //             request,
        //             HttpResponse.BodyHandlers.ofString()
        //     );
        //
        //     System.out.println(">>> STATUS: " + response.statusCode());
        //     System.out.println(">>> BODY: " + response.body());
        //
        // } catch (Exception e) {
        //     e.printStackTrace();
        // }
        N8nDto request = new N8nDto(nombreUsuario, nombreInsignia, descripcion);

        restClient
                .post()
                .uri(URL_N8N)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}
