package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Locacion.Contacto;

import java.util.List;

public class DonanteRequestDTO {
    protected final String mail;
    protected final List<Contacto> mediosDeContacto;
    protected final Documento documento;
    protected final String tipo;

    public DonanteRequestDTO(String mail, List<Contacto> mediosDeContacto, Documento documento, String tipo) {
        this.mail = mail;
        this.mediosDeContacto = mediosDeContacto;
        this.documento = documento;
        this.tipo = tipo;
    }

    public String getMail() {
        return mail;
    }

    public List<Contacto> getMediosDeContacto() {
        return mediosDeContacto;
    }

    public Documento getDocumento() {
        return documento;
    }

    public String getTipo() {
        return tipo;
    }
}
