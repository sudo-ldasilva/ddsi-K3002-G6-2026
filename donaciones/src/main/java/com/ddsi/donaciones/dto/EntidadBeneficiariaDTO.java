package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Representante.Representante;

import java.util.List;
import java.util.UUID;

public class EntidadBeneficiariaDTO {
    private final String razonSocial;
    private final String tipo;
    private final String telefono;
    private final DireccionDTO direccion;
    private final List<Representante> representantes;

    public EntidadBeneficiariaDTO(String razonSocial, String tipo, String telefono, DireccionDTO direccion,  List<Representante> representantes) {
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

    public DireccionDTO getDireccion() {
        return direccion;
    }

    public List<Representante> getRepresentantes() {
        return representantes;
    }
}
