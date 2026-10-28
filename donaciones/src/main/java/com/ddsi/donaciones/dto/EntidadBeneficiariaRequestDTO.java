package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Representante.Representante;

import java.util.List;

public class EntidadBeneficiariaRequestDTO {
    private final String razonSocial;
    private final String tipo;
    private final String telefono;
    private final DireccionRequestDTO direccion;
    private final List<Representante> representantes;

    public EntidadBeneficiariaRequestDTO(String razonSocial, String tipo, String telefono, DireccionRequestDTO direccion, List<Representante> representantes) {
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

    public DireccionRequestDTO getDireccion() {
        return direccion;
    }

    public List<Representante> getRepresentantes() {
        return representantes;
    }
}
