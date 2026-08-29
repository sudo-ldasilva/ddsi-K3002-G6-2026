package com.ddsi.donaciones.domain.Locacion;

public class Ciudad{
    private String nombre;
    private Provincia provincia;

    public Ciudad(String nombre, Provincia provincia) {
        if(nombre==null) throw new RuntimeException();
        if(provincia==null) throw new RuntimeException();
        this.nombre = nombre;
        this.provincia = provincia;
    }

    public String getNombre() {
        return nombre;
    }

    public Provincia getProvincia() {
        return provincia;
    }

    public String getUbicacionCompleta(){
        return this.nombre + ", " + this.provincia.getUbicacionCompleta();
    }
}
