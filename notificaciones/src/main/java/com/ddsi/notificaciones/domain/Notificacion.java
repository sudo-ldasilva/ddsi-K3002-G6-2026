package com.ddsi.notificaciones.domain;

// import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

import com.ddsi.notificaciones.errors.NoMasContactosException;
import com.ddsi.notificaciones.errors.NoHayContactoEnviadoException;

@Document(collection = "notificaciones")
public class Notificacion {
    @Id
    UUID uuid;

    private String mensaje;

    private ArrayList<ContactoDeNotificacion> contactos;

    private boolean enProceso; // Lo "agarra" un cron

    private EstadoNotificacion estado;

    private LocalDate fecha;

    @PersistenceCreator
    public Notificacion(String mensaje, ArrayList<ContactoDeNotificacion> contactos) {
        this.uuid = UUID.randomUUID();
        this.mensaje = mensaje;
        this.contactos = contactos;
        this.enProceso = false;
        this.estado = EstadoNotificacion.PENDIENTE;
        this.fecha = LocalDate.now();
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.uuid;
    }

    public String getMensaje() {
        return mensaje;
    }

    public ArrayList<ContactoDeNotificacion> getContactos() {
        return contactos;
    }

    public void setContactos(ArrayList<ContactoDeNotificacion> contactos) {
        this.contactos = contactos;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public boolean getEnProceso() {
        return this.enProceso;
    }

    public void setEnProceso(boolean enProceso) {
        this.enProceso = enProceso;
    }

    public void actualizarEstado() {
        if (contactos.stream().allMatch(c -> c.getEstado().equals(EstadoNotificacion.FALLIDA))) {
            this.estado = EstadoNotificacion.FALLIDA;
        }

        else if (contactos.stream().anyMatch(c -> c.getEstado().equals(EstadoNotificacion.RECIBIDA))) {
            this.estado = EstadoNotificacion.RECIBIDA;
        }

        else if (contactos.stream().anyMatch(c -> c.getEstado().equals(EstadoNotificacion.ENVIADA))) {
            this.estado = EstadoNotificacion.ENVIADA;
        }

        else {
            this.estado = EstadoNotificacion.PENDIENTE;
        }
    }

    public EstadoNotificacion getEstado() {
        return this.estado;
    }

    public ContactoDeNotificacion getSiguienteContactoAIntentar() {
        for (ContactoDeNotificacion cn : contactos) {
            if (cn.getEstado().equals(EstadoNotificacion.PENDIENTE)) return cn;
        }
        throw new NoMasContactosException();
    }

    public ContactoDeNotificacion getContactoEnviado() {
        for (ContactoDeNotificacion cn : contactos) {
            if (cn.getEstado().equals(EstadoNotificacion.ENVIADA)) return cn;
        }
        throw new NoHayContactoEnviadoException();
    }
}
