package com.ddsi.donaciones.domain.Representante;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;

public class RepresentantePersonaJuridica extends Representante {
    private PersonaJuridica personaJuridica;

    public RepresentantePersonaJuridica(Contacto mail, PersonaJuridica personaJuridica) /*throws Exception*/ {
        // if(personaJuridica==null) throw new Exception();
        super(mail);
        this.personaJuridica = personaJuridica;
    }

    public PersonaJuridica getPersonaJuridica() {
        return personaJuridica;
    }
}
