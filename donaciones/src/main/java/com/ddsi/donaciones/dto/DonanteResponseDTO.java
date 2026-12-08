package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Documento;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class DonanteResponseDTO {
    private final UUID uuid;
    protected final String mail;
    protected final Documento documento;
    protected final String tipo;
    /** Fecha de alta como donante (null en donantes registrados antes de que se guardara). */
    private LocalDate donanteDesde;

    public DonanteResponseDTO(UUID uuid, String mail, List<ContactoResponseDTO> mediosDeContacto, Documento documento, String tipo) {
        this.uuid = uuid;
        this.mail = mail;
        this.documento = documento;
        this.tipo = tipo;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getMail() {
        return mail;
    }

    public Documento getDocumento() {
        return documento;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDate getDonanteDesde() {
        return donanteDesde;
    }

    public DonanteResponseDTO conDonanteDesde(LocalDate donanteDesde) {
        this.donanteDesde = donanteDesde;
        return this;
    }
}
