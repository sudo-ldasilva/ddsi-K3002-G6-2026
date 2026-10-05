package com.ddsi.logistica.dto;

import java.util.UUID;

public class NotificacionEntregaNoRecibidaDTO {
    private UUID uuidEntrega;
    private String justificacion;

    public NotificacionEntregaNoRecibidaDTO() { }
    public NotificacionEntregaNoRecibidaDTO(UUID uuidEntrega, String justificacion) {
        this.uuidEntrega = uuidEntrega;
        this.justificacion = justificacion;
    }

    public UUID getUuidEntrega() {
        return this.uuidEntrega;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public void setUUID(UUID uuid) {
        this.uuidEntrega = uuid;
    }

    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }
}
