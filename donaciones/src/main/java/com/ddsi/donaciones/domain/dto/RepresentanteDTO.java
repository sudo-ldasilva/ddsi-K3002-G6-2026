package com.ddsi.donaciones.domain.dto;

import com.ddsi.donaciones.domain.Contacto;

public class RepresentanteDTO {
    private Contacto contacto;

    public RepresentanteDTO(Contacto contacto) {
        this.contacto = contacto;
    }

    public Contacto getContacto() {return contacto;}
}
