package com.ddsi.donaciones.dto;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.Donante.TipoPersonaJuridica;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Donante.Documento;

public class PersonaJuridicaDTO extends DonanteDTO {
    private String razonSocial;
    private TipoPersonaJuridica tipoPersonaJuridica;
    private String rubro;
    private ArrayList<Representante> representantes;

    public PersonaJuridicaDTO() {}
    public PersonaJuridicaDTO(String mail, Documento documento, String razonSocial, TipoPersonaJuridica tipo, String rubro, ArrayList<Contacto> mediosDeContacto, ArrayList<Representante> representantes) {
        super(mail, mediosDeContacto, documento, "Juridica");
        this.razonSocial = razonSocial;
        this.tipoPersonaJuridica = tipo;
        this.rubro = rubro;
        this.representantes = representantes;
    }

    public String getMail() { return mail; };
    public ArrayList<Contacto> getMediosDeContacto() { return mediosDeContacto; };
    public Documento getDocumento() { return documento; };
    public String getRazonSocial() { return razonSocial; };
    public TipoPersonaJuridica getTipoPersonaJuridica() { return tipoPersonaJuridica; };
    public String getRubro() { return rubro; };
    public ArrayList<Representante> getRepresentantes() { return representantes; }
}
