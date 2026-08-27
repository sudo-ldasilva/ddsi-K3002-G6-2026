package com.ddsi.donaciones.domain;

public class RepresentanteEntidadBeneficiaria extends Representante{
    private EntidadBeneficiaria entidadBeneficiaria;

    public RepresentanteEntidadBeneficiaria(Contacto mail, EntidadBeneficiaria entidadBeneficiaria) /*throws Exception*/ {
        // if(entidadBeneficiaria==null) throw new Exception();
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
