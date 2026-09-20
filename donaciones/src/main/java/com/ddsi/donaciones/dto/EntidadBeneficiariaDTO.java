package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Representante.Representante;

import java.util.ArrayList;

public class EntidadBeneficiariaDTO {
    private String razonSocial;
    private String tipo;
    private String telefono;
    private Direccion direccion;
    private ArrayList<Representante> representantes;

    public EntidadBeneficiariaDTO() {}

    public EntidadBeneficiariaDTO(String razonSocial, String tipo, String telefono, Direccion direccion,  ArrayList<Representante> representantes) {
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.representantes = representantes;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getTipo() {
        return tipo;
    }

    public String getTelefono() {
        return telefono;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public ArrayList<Representante> getRepresentantes() {
        return representantes;
    }
}
