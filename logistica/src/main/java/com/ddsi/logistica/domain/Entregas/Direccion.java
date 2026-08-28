package com.ddsi.logistica.domain.Entregas;

import com.ddsi.logistica.dto.DireccionDTO;

public class Direccion {
    private String direccion;
    private String ciudad;
    private String pais;
    private float latitud;
    private float longitud;

    public Direccion() { }

    public Direccion(String direccion, String ciudad, String pais) {
        this(direccion, ciudad, pais , 0, 0);
    }

    public Direccion(String direccion, String ciudad, String pais, float latitud, float longitud) {
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.pais = pais;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getPais() {
        return pais;
    }

    public float getLatitud() {
        return latitud;
    }

    public float getLongitud() {
        return longitud;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public void setLatitud(float latitud) {
        this.latitud = latitud;
    }

    public void setLongitud(float longitud) {
        this.longitud = longitud;
    }

    public String getDireccionCompleta() {
        return (direccion + ", " + ciudad + ", " + pais);
    }

    public DireccionDTO toDTO(){
        return new DireccionDTO(this.latitud, this.longitud);
    }
}
