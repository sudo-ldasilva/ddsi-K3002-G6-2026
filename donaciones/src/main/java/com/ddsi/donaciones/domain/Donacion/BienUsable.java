package com.ddsi.donaciones.domain.Donacion;

public class BienUsable extends Bien {
    private boolean esUsado;

    public BienUsable (String descripcion, String foto, Subcategoria subcategoria, boolean esUsado) throws Exception {
        if(!subcategoria.getCategoria().esUsable()) throw new Exception();
        super(descripcion, foto, subcategoria);
        this.esUsado = esUsado;
    }

    public boolean getEsUsado() {
        return esUsado;
    }
}
