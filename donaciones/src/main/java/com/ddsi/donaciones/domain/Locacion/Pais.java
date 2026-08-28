package com.ddsi.donaciones.domain.Locacion;

public class Pais{
    private String nombre;

    public Pais(String nombre) /*throws Exception*/ {
        // if(nombre==null) throw new Exception();
        this.nombre = nombre;
    }

    public String getNombre(){
        return this.nombre;
    }
}
