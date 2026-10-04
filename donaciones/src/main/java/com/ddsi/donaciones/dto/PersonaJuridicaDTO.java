package com.ddsi.donaciones.dto;

import java.util.List;

import com.ddsi.donaciones.domain.Donante.TipoPersonaJuridica;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Donante.Documento;

public class PersonaJuridicaDTO extends DonanteDTO {
    private final String razonSocial;
    private final TipoPersonaJuridica tipoPersonaJuridica;
    private final String rubro;
    private final List<Representante> representantes;

    public PersonaJuridicaDTO(String mail, Documento documento, String razonSocial, TipoPersonaJuridica tipo, String rubro, List<Contacto> mediosDeContacto, List<Representante> representantes) {
        super(mail, mediosDeContacto, documento, "Juridica");
        this.razonSocial = razonSocial;
        this.tipoPersonaJuridica = tipo;
        this.rubro = rubro;
        this.representantes = representantes;
    }

    public String getRazonSocial() { return razonSocial; }
    public TipoPersonaJuridica getTipoPersonaJuridica() { return tipoPersonaJuridica; }
    public String getRubro() { return rubro; }
    public List<Representante> getRepresentantes() { return representantes; }
}
