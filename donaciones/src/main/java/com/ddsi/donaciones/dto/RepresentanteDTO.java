package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Contacto;

public class RepresentanteDTO {
    private Contacto contacto;

    public RepresentanteDTO(Contacto contacto) {
        this.contacto = contacto;
    }

    public Contacto getContacto() {return contacto;}
}
