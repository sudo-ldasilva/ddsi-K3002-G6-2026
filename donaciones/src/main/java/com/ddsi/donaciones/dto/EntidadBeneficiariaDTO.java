package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Representante.Representante;

import java.util.List;

public class EntidadBeneficiariaDTO {
    private final String razonSocial;
    private final String tipo;
    private final String telefono;
    private final Direccion direccion;
    private final List<Representante> representantes;

    public EntidadBeneficiariaDTO(String razonSocial, String tipo, String telefono, Direccion direccion,  List<Representante> representantes) {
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

    public List<Representante> getRepresentantes() {
        return representantes;
    }
}
