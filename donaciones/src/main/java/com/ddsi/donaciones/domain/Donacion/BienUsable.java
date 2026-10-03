package com.ddsi.donaciones.domain.Donacion;

import jakarta.persistence.*;


@Entity
@DiscriminatorValue("Usable")
public class BienUsable extends Bien {

    @Column
    private boolean esUsado;


    public BienUsable() {
    }

    public BienUsable (String descripcion, String foto, Subcategoria subcategoria, boolean esUsado, double peso, double volumen){
        if(!subcategoria.getCategoria().getEsUsable()) throw new RuntimeException();
        super(descripcion, foto, subcategoria, peso, volumen);
        this.esUsado = esUsado;
    }


    public boolean getEsUsado() {
        return esUsado;
    }


    public void setEsUsado(boolean esUsado) {
        this.esUsado = esUsado;
    }
}
