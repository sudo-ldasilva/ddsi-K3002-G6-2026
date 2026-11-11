package com.ddsi.notificaciones.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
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

    @Value("${twilio.whatsapp.content-sid:}")
    private String contentSid;

    @Value("${twilio.whatsapp.content-variables-count:0}")
    private int cantidadVariables;

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
    }

    @Override
    public String enviarWsp(String direccion, String mensaje) {
        PhoneNumber to = new PhoneNumber("whatsapp:" + direccion);
        PhoneNumber de = new PhoneNumber(from);

        MessageCreator creator;
        if (contentSid.isBlank()) {
            creator = Message.creator(to, de, mensaje);
        } else {
            creator = Message.creator(to, de, (String) null)
                    .setContentSid(contentSid);

            if (cantidadVariables > 0) {
                String texto = mensaje.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
                StringBuilder vars = new StringBuilder("{");
                for (int i = 1; i <= cantidadVariables; i++) {
                    String valor = (i == 1) ? texto : "-";
                    vars.append("\"").append(i).append("\":\"").append(valor).append("\"");
                    if (i < cantidadVariables) vars.append(",");
                }
                vars.append("}");
                creator.setContentVariables(vars.toString());
            }
        }

        String messageSid = creator.create().getSid();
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
                    EstadoNotificacion.ENVIADA;

            case SENT, DELIVERED, READ ->
                    EstadoNotificacion.RECIBIDA;

            case FAILED, UNDELIVERED ->
                    EstadoNotificacion.FALLIDA;

            default ->
                    EstadoNotificacion.FALLIDA;
        };
    }
}
