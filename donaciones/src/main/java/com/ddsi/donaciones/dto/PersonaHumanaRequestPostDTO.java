package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Genero;

public class PersonaHumanaRequestPostDTO extends DonanteRequestDTO {
    private final String nombreYApellido;
    private final Integer edad;
    private final Genero genero;
    private final DireccionRequestDTO direccion;

    public PersonaHumanaRequestPostDTO(String mail, Documento documento, String tipo, String nombreYApellido, Integer edad, Genero genero, DireccionRequestDTO direccion) {
        super(mail, documento, tipo);
        this.nombreYApellido = nombreYApellido;
        this.edad = edad;
        this.genero = genero;
        this.direccion = direccion;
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
}
