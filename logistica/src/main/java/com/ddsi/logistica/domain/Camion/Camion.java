package com.ddsi.logistica.domain.Camion;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "camiones")
public class Camion {
    @Id
    private String patente;

    private float capacidadVolumen;
    private float capacidadCarga;
    private float altura;
    private boolean disponible;
    private boolean activo; // Camion eliminado (eliminado lógico)
    private String email;   // Mail del chofer asignado: null hasta que se registre un chofer con esta patente

    public Camion() { }

    public Camion(String patente, float capacidadVolumen, float capacidadCarga, float altura, boolean disponible) {
        this.patente = patente;
        this.capacidadVolumen = capacidadVolumen;
        this.capacidadCarga = capacidadCarga;
        this.altura = altura;
        this.disponible = disponible;
        this.activo = true;
    }

    public String getPatente() {
        return patente;
    }

    public float getCapacidadVolumen() {
        return capacidadVolumen;
    }

    public float getCapacidadCarga() {
        return capacidadCarga;
    }

    public float getAltura() {
        return altura;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public void setCapacidadVolumen(float capacidadVolumen) {
        this.capacidadVolumen = capacidadVolumen;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setCapacidadCarga(float capacidadCarga) {
        this.capacidadCarga = capacidadCarga;
    }

    public void setAltura(float altura) {
        this.altura = altura;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public boolean getDisponible() {
        return disponible;
    }

    private boolean soportaPeso(double pesoEntrega) {
        return this.capacidadCarga >= pesoEntrega;
    }

    private boolean soportaVolumen(double volumenEntrega) {
        return capacidadVolumen >= volumenEntrega;
    }

    public boolean soportaEntrega(double pesoEntrega, double volumenEntrega) {
        return this.soportaPeso(pesoEntrega) && this.soportaVolumen(volumenEntrega);
    }

    /** No viaja en el JSON de las rutas: el mail del chofer solo lo ve un administrador (ver CamionesController y GraphQL). */
    @JsonIgnore
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean tieneChofer() {
        return email != null && !email.isBlank();
    }

    public boolean getActivo() {
        return this.activo;
    }

    public void setActivo(boolean b) {
        this.activo = b;
    }
}
