package com.ddsi.notificaciones.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class TextBeeSMS implements EnvioSMSAdapter {

    @Value("${textbee.api.key}")
    private String apiKey;

    @Value("${textbee.base.url}")
    private String baseUrl;

    @Value("${textbee.device.id}")
    private String deviceId;

    private final RestTemplate restTemplate = new RestTemplate();

    private record TextBeeSmsRequest(List<String> recipients, String message) {}

    @Override
    public void enviarSMS(String direccion, String mensaje) {
        String url = baseUrl + "/devices/" + deviceId + "/send-sms";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);

        TextBeeSmsRequest body = new TextBeeSmsRequest(List.of(direccion), mensaje);
        HttpEntity<TextBeeSmsRequest> request = new HttpEntity<>(body, headers);

        try {
            restTemplate.postForEntity(url, request, String.class);
        } catch (RestClientException e) {
            throw new RuntimeException("Error enviando SMS con TextBee: " + e.getMessage(), e);
        }
    }
}
