package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;


@Entity
@DiscriminatorValue("Usable")
public class BienDonadoUsable extends BienDonado {

    @Column
    private Boolean esUsado;


    public BienDonadoUsable() {
    }

    public BienDonadoUsable(int cantidad, Bien bien, String foto, Boolean esUsado){
        if(!bien.getSubcategoria().getCategoria().getEsUsable() || esUsado == null) throw new UnprocessableEntityException();
        super(cantidad, bien, foto);
        this.esUsado = esUsado;
    }


    public boolean getEsUsado() {
        return esUsado;
    }


    public void setEsUsado(boolean esUsado) {
        this.esUsado = esUsado;
    }

}
