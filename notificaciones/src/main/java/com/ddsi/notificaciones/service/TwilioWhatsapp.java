package com.ddsi.notificaciones.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;

@Service
public class TwilioWhatsapp implements EnvioWhatsAppAdapter {

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.whatsapp.from}")
    private String from;

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
    }

    @Override
    public String enviarWsp(String direccion, String mensaje) {

        Message response = Message.creator(
                new PhoneNumber("whatsapp:" + direccion),
                new PhoneNumber(from),
                mensaje
        ).create();

        String messageSid = response.getSid();

        System.out.println("WhatsApp Message SID: " + messageSid); // TODO Borrar

        return messageSid;
    }

    @Override
    public EstadoNotificacion confirmarRecepcion(ContactoDeNotificacion contacto) {

        Message message = Message
                .fetcher(contacto.getIdExternal())
                .fetch();

        Message.Status status = message.getStatus();

        System.out.println("WhatsApp status: " + status); // TODO Borrar

        return switch (status) {
            case QUEUED, ACCEPTED, SCHEDULED, SENDING ->
                    EstadoNotificacion.PENDIENTE;

            case SENT, DELIVERED, READ ->
                    EstadoNotificacion.ENVIADA;

            case FAILED, UNDELIVERED ->
                    EstadoNotificacion.FALLIDA;

            default ->
                    EstadoNotificacion.PENDIENTE;
        };
    }
}
