package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Genero;

import java.util.ArrayList;

public class PersonaHumanaDTO extends DonanteDTO{
    private String nombreYApellido;
    private int edad;
    private Genero genero;
    private Direccion direccion;
    private Contacto medioPredeterminado;

    public PersonaHumanaDTO() {
    }

    public PersonaHumanaDTO(String mail, Documento documento, String nombreYApellido, int edad, Genero genero, Direccion direccion, Contacto medioPredeterminado, ArrayList<Contacto> mediosDeContacto) {
        super(mail, mediosDeContacto, documento, "Humana");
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
