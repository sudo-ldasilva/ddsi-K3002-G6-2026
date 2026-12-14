package com.ddsi.notificaciones.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;

@Service
public class TextBeeSMS implements EnvioSMSAdapter {

    @Value("${textbee.api.key}")
    private String apiKey;

    @Value("${textbee.base.url}")
    private String baseUrl;

    @Value("${textbee.device.id}")
    private String deviceId;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String enviarSMS(String direccion, String mensaje) {
        record TextBeeSmsRequest(List<String> recipients, String message) {}

        record Data(
            boolean success,
            String message,
            String smsBatchId,
            int recipientCount
        ) {}
        record TextBeeSmsResponse(Data data) {}

        String url = baseUrl + "/devices/" + deviceId + "/send-sms";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);

        TextBeeSmsRequest body = new TextBeeSmsRequest(List.of(direccion), mensaje);
        HttpEntity<TextBeeSmsRequest> request = new HttpEntity<>(body, headers);

        ResponseEntity<TextBeeSmsResponse> response =
            restTemplate.postForEntity(url, request, TextBeeSmsResponse.class);

        TextBeeSmsResponse resp = response.getBody();

        if (resp != null && resp.data() != null) {
            String smsBatchId = resp.data().smsBatchId();
            // System.out.println("SMS Batch ID: " + smsBatchId); // TODO Borrar
            return smsBatchId;
        }

        return "";
    }

    @Override
    public EstadoNotificacion confirmarRecepcion(ContactoDeNotificacion contacto) {
        record Batch(
            int successCount,
            int failureCount,
            String status
        ) {}

        record Message(
            String status
        ) {}

        record Data(
            Batch batch,
            List<Message> messages
        ) {}

        record TextBeeStatusResponse(Data data) {}

        String url = baseUrl + "/devices/" + deviceId + "/sms-batch/" + contacto.getIdExternal();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<TextBeeStatusResponse> response =
            restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    TextBeeStatusResponse.class
            );

        TextBeeStatusResponse resp = response.getBody();

        if (resp != null && resp.data() != null && resp.data().batch() != null) {
            Batch batch = resp.data().batch();

            System.out.println("[SMS] Batch status: " + batch.status());
            System.out.println("[SMS] Success count: " + batch.successCount());
            System.out.println("[SMS] Failure count: " + batch.failureCount());

            if (batch.failureCount() > 0) {
                return EstadoNotificacion.FALLIDA;
            }

            if (batch.successCount() > 0) {
                return EstadoNotificacion.RECIBIDA;
            }
        }

        return EstadoNotificacion.ENVIADA;
    }
}
