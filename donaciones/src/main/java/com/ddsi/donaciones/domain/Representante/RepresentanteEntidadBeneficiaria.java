package com.ddsi.donaciones.domain.Representante;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.Locacion.Contacto;

public class RepresentanteEntidadBeneficiaria extends Representante{
    private EntidadBeneficiaria entidadBeneficiaria;

    public RepresentanteEntidadBeneficiaria(Contacto mail, EntidadBeneficiaria entidadBeneficiaria) {
        if(entidadBeneficiaria==null) throw new RuntimeException();
        super(mail);
        this.entidadBeneficiaria = entidadBeneficiaria;
    }

    public EntidadBeneficiaria getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }

    public void setEntidadBeneficiaria(EntidadBeneficiaria entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }
}
