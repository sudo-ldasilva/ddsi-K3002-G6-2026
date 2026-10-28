package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Genero;

import java.util.List;
import java.util.UUID;

public class PersonaHumanaResponseDTO extends DonanteResponseDTO {
    private final String nombreYApellido;
    private final Integer edad;
    private final Genero genero;
    private final DireccionDTO direccion;
    private final ContactoResponseDTO medioPredeterminado;

    public PersonaHumanaResponseDTO(UUID uuid, String mail, Documento documento, String nombreYApellido, Integer edad, Genero genero, DireccionDTO direccion, ContactoResponseDTO medioPredeterminado, List<ContactoResponseDTO> mediosDeContacto) {
        super(uuid ,mail, mediosDeContacto, documento, "Humana");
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

    public DireccionDTO getDireccion() {
        return direccion;
    }

    public ContactoResponseDTO getMedioPredeterminado() {
        return medioPredeterminado;
    }
}
