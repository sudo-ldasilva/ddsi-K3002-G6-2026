package com.ddsi.donaciones.domain.Representante;

import com.ddsi.donaciones.domain.Locacion.Contacto;

public class Representante {
    private Contacto contacto;

    public Representante(Contacto contacto) {
        if(contacto==null) throw new RuntimeException();
        this.contacto = contacto;
    }

    public Contacto getContacto() {
        return contacto;
    }

    public void setContacto(Contacto contacto) {
        this.contacto = contacto;
    }
}
