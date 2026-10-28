package com.ddsi.donaciones.dto;

public class DireccionRequestDTO {
    private final String callePrincipal;
    private final String calleEntre1;
    private final String calleEntre2;
    private final String altura;
    private final String nroDepartamento;
    private final Long ciudadId;

    public DireccionRequestDTO(String callePrincipal, String calleEntre1, String calleEntre2, String altura, String nroDepartamento, Long ciudadId) {
        this.callePrincipal = callePrincipal;
        this.calleEntre1 = calleEntre1;
        this.calleEntre2 = calleEntre2;
        this.altura = altura;
        this.nroDepartamento = nroDepartamento;
        this.ciudadId = ciudadId;
    }

    public String getCallePrincipal() {
        return callePrincipal;
    }

    public String getCalleEntre1() {
        return calleEntre1;
    }

    public String getCalleEntre2() {
        return calleEntre2;
    }

    public String getAltura() {
        return altura;
    }

    public String getNroDepartamento() {
        return nroDepartamento;
    }

    public Long getCiudadId() {
        return ciudadId;
    }
}
