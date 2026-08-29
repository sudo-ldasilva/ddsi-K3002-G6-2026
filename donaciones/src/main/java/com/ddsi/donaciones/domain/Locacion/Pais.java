package com.ddsi.donaciones.domain.Locacion;

public class Pais{
    private String nombre;

    public Pais(String nombre) {
        if(nombre==null) throw new RuntimeException();
        this.nombre = nombre;
    }

    public String getNombre(){
        return this.nombre;
    }
}
