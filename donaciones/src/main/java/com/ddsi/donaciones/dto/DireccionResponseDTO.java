package com.ddsi.donaciones.dto;

import java.util.UUID;

public class DireccionResponseDTO {
    private final UUID uuid;
    private final String callePrincipal;
    private final String calleEntre1;
    private final String calleEntre2;
    private final String altura;
    private final String nroDepartamento;
    private final Long ciudadId;
    // Coordenadas que guarda el geolocalizador al registrar la dirección (null si no se geolocalizó)
    private final Float latitud;
    private final Float longitud;

    public DireccionResponseDTO(UUID uuid, String callePrincipal, String calleEntre1, String calleEntre2, String altura, String nroDepartamento, Long ciudadId) {
        this(uuid, callePrincipal, calleEntre1, calleEntre2, altura, nroDepartamento, ciudadId, null, null);
    }

    public DireccionResponseDTO(UUID uuid, String callePrincipal, String calleEntre1, String calleEntre2, String altura, String nroDepartamento, Long ciudadId, Float latitud, Float longitud) {
        this.uuid = uuid;
        this.callePrincipal = callePrincipal;
        this.calleEntre1 = calleEntre1;
        this.calleEntre2 = calleEntre2;
        this.altura = altura;
        this.nroDepartamento = nroDepartamento;
        this.ciudadId = ciudadId;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Float getLatitud() {
        return latitud;
    }

    public Float getLongitud() {
        return longitud;
    }

    public UUID getUuid() {
        return this.uuid;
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
