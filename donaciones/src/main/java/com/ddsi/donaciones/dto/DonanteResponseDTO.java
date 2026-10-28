package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Donante.Documento;

import java.util.List;
import java.util.UUID;

public class DonanteResponseDTO {
    private final UUID uuid;
    protected final String mail;
    protected final List<ContactoResponseDTO> mediosDeContacto;
    protected final Documento documento;
    protected final String tipo;

    public DonanteResponseDTO(UUID uuid, String mail, List<ContactoResponseDTO> mediosDeContacto, Documento documento, String tipo) {
        this.uuid = uuid;
        this.mail = mail;
        this.mediosDeContacto = mediosDeContacto;
        this.documento = documento;
        this.tipo = tipo;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getMail() {
        return mail;
    }

    public List<ContactoResponseDTO> getMediosDeContacto() {
        return mediosDeContacto;
    }

    public Documento getDocumento() {
        return documento;
    }

    public String getTipo() {
        return tipo;
    }
}
