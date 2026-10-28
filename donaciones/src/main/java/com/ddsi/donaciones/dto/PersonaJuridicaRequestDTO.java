package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.TipoPersonaJuridica;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Representante.Representante;

import java.util.List;

public class PersonaJuridicaRequestDTO extends DonanteRequestDTO {
    private final String razonSocial;
    private final TipoPersonaJuridica tipoPersonaJuridica;
    private final String rubro;
    private final List<Representante> representantes;

    public PersonaJuridicaRequestDTO(String mail, List<ContactoRequestDTO> mediosDeContacto, Documento documento, String tipo, String razonSocial, TipoPersonaJuridica tipoPersonaJuridica, String rubro, List<Representante> representantes) {
        super(mail, mediosDeContacto, documento, tipo);
        this.razonSocial = razonSocial;
        this.tipoPersonaJuridica = tipoPersonaJuridica;
        this.rubro = rubro;
        this.representantes = representantes;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public TipoPersonaJuridica getTipoPersonaJuridica() {
        return tipoPersonaJuridica;
    }

    public String getRubro() {
        return rubro;
    }

    public List<Representante> getRepresentantes() {
        return representantes;
    }
}
