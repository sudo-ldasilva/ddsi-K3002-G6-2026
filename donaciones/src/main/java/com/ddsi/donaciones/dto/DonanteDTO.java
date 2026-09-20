package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Donante.Documento;

import java.util.ArrayList;

public class DonanteDTO {
    protected String mail;
    protected ArrayList<Contacto> mediosDeContacto;
    protected Documento documento;
    protected String tipo;

    public DonanteDTO() {
    }

    public DonanteDTO(String mail, ArrayList<Contacto> mediosDeContacto, Documento documento,  String tipo) {
        this.mail = mail;
        this.mediosDeContacto = mediosDeContacto;
        this.documento = documento;
        this.tipo = tipo;
    }

    public String getMail() {
        return mail;
    }

    public ArrayList<Contacto> getMediosDeContacto() {
        return mediosDeContacto;
    }

    public Documento getDocumento() {
        return documento;
    }

    public String getTipo() {
        return tipo;
    }
}
