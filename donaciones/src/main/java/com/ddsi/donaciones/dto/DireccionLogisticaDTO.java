package com.ddsi.donaciones.dto;

public class DireccionLogisticaDTO {
    private final String direccion;
    private final String ciudad;
    private final String pais;

    public DireccionLogisticaDTO(String direccion, String ciudad, String pais) {
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.pais = pais;
    }

    public String getCallePrincipal() {
        return direccion;
    }

    public String getCalleEntre1() {
        return ciudad;
    }

    public String getCalleEntre2() {
        return pais;
    }
}
