package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;


@Entity
@DiscriminatorValue("Usable")
public class BienDonadoUsable extends BienDonado {

    @Column
    private boolean esUsado;


    public BienDonadoUsable() {
    }

    public BienDonadoUsable(int cantidad, Bien bien, boolean esUsado){
        if(!bien.getSubcategoria().getCategoria().getEsUsable()) throw new UnprocessableEntityException();
        super(cantidad, bien);
        this.esUsado = esUsado;
    }


    public boolean getEsUsado() {
        return esUsado;
    }


    public void setEsUsado(boolean esUsado) {
        this.esUsado = esUsado;
    }

}
