package com.ddsi.logistica.domain.Entregas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// TODO Falta hacerle el save previo a guardar DonacionIndependiente, Parada y Entrega
@Entity
@Table(
    name = "direccion",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"direccion", "ciudad", "pais"}
    )
)
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String direccion;

    @Column
    private String ciudad;

    @Column
    private String pais;

    @Column
    private float latitud;

    @Column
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
}
