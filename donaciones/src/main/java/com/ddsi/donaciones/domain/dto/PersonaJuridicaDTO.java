package com.ddsi.donaciones.domain.dto;

import com.ddsi.donaciones.domain.*;
import java.util.ArrayList;

public class PersonaJuridicaDTO extends DonanteDTO {
    private String razonSocial;
    private TipoPersonaJuridica tipo;
    private String rubro;
    private ArrayList<Representante> representantes;

    public PersonaJuridicaDTO() {}
    public PersonaJuridicaDTO(String mail, Documento documento, String razonSocial, TipoPersonaJuridica tipo, String rubro, ArrayList<Contacto> mediosDeContacto, ArrayList<Representante> representantes) {
        super(mail, mediosDeContacto, documento);
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.rubro = rubro;
        this.representantes = representantes;
    }

    public String getMail() { return mail; };
    public ArrayList<Contacto> getMediosDeContacto() { return mediosDeContacto; };
    public Documento getDocumento() { return documento; };
    public String getRazonSocial() { return razonSocial; };
    public TipoPersonaJuridica getTipo() { return tipo; };
    public String getRubro() { return rubro; };
    public ArrayList<Representante> getRepresentantes() { return representantes; }
}
