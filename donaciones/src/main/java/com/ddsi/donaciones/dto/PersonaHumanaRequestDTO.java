package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Locacion.Contacto;

import java.util.List;

public class PersonaHumanaRequestDTO extends DonanteRequestDTO {
    private final String nombreYApellido;
    private final Integer edad;
    private final Genero genero;
    private final DireccionDTO direccion;
    private final ContactoRequestDTO medioPredeterminado;

    public PersonaHumanaRequestDTO(String mail, List<ContactoRequestDTO> mediosDeContacto, Documento documento, String tipo, String nombreYApellido, Integer edad, Genero genero, DireccionDTO direccion, ContactoRequestDTO medioPredeterminado) {
        super(mail, mediosDeContacto, documento, tipo);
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

    public ContactoRequestDTO getMedioPredeterminado() {
        return medioPredeterminado;
    }
}
