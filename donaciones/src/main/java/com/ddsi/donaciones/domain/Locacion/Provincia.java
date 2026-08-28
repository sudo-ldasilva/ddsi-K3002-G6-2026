package com.ddsi.donaciones.domain.Locacion;

public class Provincia{
    private String nombre;
    private Pais pais;

    public Provincia(String nombre, Pais pais) /*throws Exception*/ {
        // if(nombre==null) throw new Exception();
        // if(pais==null) throw new Exception();
        this.nombre = nombre;
        this.pais = pais;
    }

    public String getNombre(){
        return this.nombre;
    }

    public Pais getPais(){
        return this.pais;
    }

    public String getUbicacionCompleta(){
        return this.nombre + ", " + this.pais.getNombre();
    }
}
