package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;


@Entity
@DiscriminatorValue("Usable")
public class BienUsable extends Bien {

    @Column
    private boolean esUsado;


    public BienUsable() {
    }

    public BienUsable (String descripcion, String foto, Subcategoria subcategoria, boolean esUsado, double peso, double volumen){
        if(!subcategoria.getCategoria().getEsUsable()) throw new UnprocessableEntityException();
        super(descripcion, foto, subcategoria, peso, volumen);
        this.esUsado = esUsado;
    }


    public boolean getEsUsado() {
        return esUsado;
    }


    public void setEsUsado(boolean esUsado) {
        this.esUsado = esUsado;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        if(!subcategoria.getCategoria().getEsUsable()) throw new UnprocessableEntityException();
        super.setSubcategoria(subcategoria);
    }
}
