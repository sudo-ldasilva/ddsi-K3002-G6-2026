package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Representante.Representante;

import java.util.List;
import java.util.UUID;

public class EntidadBeneficiariaResponseDTO {
    private final UUID uuid;
    private final String razonSocial;
    private final String tipo;
    private final String telefono;
    private final UUID direccion;
    private final List<Representante> representantes;

    public EntidadBeneficiariaResponseDTO(UUID uuid, String razonSocial, String tipo, String telefono, UUID direccion, List<Representante> representantes) {
        this.uuid = uuid;
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.representantes = representantes;
    }

    public UUID getUuid() {
        return uuid;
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

    public UUID getDireccion() {
        return direccion;
    }

    public List<Representante> getRepresentantes() {
        return representantes;
    }
}
