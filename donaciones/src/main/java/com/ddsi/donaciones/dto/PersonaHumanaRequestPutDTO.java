package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Genero;

public class PersonaHumanaRequestPutDTO extends DonanteRequestDTO {
    private final String nombreYApellido;
    private final Integer edad;
    private final Genero genero;
    private final DireccionRequestDTO direccion;
    private final Long medioPredeterminado;

    public PersonaHumanaRequestPutDTO(String mail, Documento documento, String tipo, String nombreYApellido, Integer edad, Genero genero, DireccionRequestDTO direccion, Long medioPredeterminado) {
        super(mail, documento, tipo);
        this.nombreYApellido = nombreYApellido;
        this.edad = edad;
        this.genero = genero;
        this.direccion = direccion;
        this.medioPredeterminado = medioPredeterminado;
    }

    public String getNombreYApellido() {
        return nombreYApellido;
    }

    public Integer getEdad() {
        return edad;
    }

    public Genero getGenero() {
        return genero;
    }

    public DireccionRequestDTO getDireccion() {
        return direccion;
    }

    public Long getMedioPredeterminado() {
        return medioPredeterminado;
    }
}
