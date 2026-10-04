package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Genero;

import java.util.List;
import java.util.UUID;

public class PersonaHumanaDTO extends DonanteDTO{
    private final String nombreYApellido;
    private final int edad;
    private final Genero genero;
    private final Direccion direccion;
    private final Contacto medioPredeterminado;

    public PersonaHumanaDTO(UUID uuid, String mail, Documento documento, String nombreYApellido, int edad, Genero genero, Direccion direccion, Contacto medioPredeterminado, List<Contacto> mediosDeContacto) {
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

    public int getEdad() {
        return edad;
    }

    public Genero getGenero() {
        return genero;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public Contacto getMedioPredeterminado() {
        return medioPredeterminado;
    }
}
