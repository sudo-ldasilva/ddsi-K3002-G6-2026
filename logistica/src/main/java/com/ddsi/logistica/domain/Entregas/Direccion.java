package com.ddsi.logistica.domain.Entregas;

import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "direcciones")
public class Direccion {

    @Id
    private UUID uuid;

    private String direccion;
    private String ciudad;
    private String pais;
    private float latitud;
    private float longitud;

    public Direccion() { }

    public Direccion(UUID uuid, String direccion, String ciudad, String pais) {
        this(uuid, direccion, ciudad, pais , 0, 0);
    }

    public Direccion(UUID uuid, String direccion, String ciudad, String pais, float latitud, float longitud) {
        this.uuid = uuid;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.pais = pais;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public UUID getUuid() {
        return this.uuid;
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Direccion otra = (Direccion) obj;
        return uuid != null && uuid.equals(otra.uuid);
    }

    @Override
    public int hashCode() {
        return uuid != null ? uuid.hashCode() : 0;
    }
}
