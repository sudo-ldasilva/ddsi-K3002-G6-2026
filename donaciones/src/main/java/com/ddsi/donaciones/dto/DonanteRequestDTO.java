package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Documento;

public class DonanteRequestDTO {
    protected final String mail;
    protected final Documento documento;
    protected final String tipo;

    public DonanteRequestDTO(String mail, Documento documento, String tipo) {
        this.mail = mail;
        this.documento = documento;
        this.tipo = tipo;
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
}
