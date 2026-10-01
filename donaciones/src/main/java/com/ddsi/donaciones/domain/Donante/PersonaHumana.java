package com.ddsi.donaciones.domain.Donante;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.Locacion.Direccion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.ddsi.donaciones.domain.Locacion.Contacto;

@Entity
public class PersonaHumana extends Donante{
    @Column
    private String nombreYApellido;

    @Column
    private int edad;

    @Transient
    private Genero genero;

    @Transient
    private Direccion direccion;

    @Transient
    private Contacto medioPredeterminado;

    public PersonaHumana() { super(); }

    public PersonaHumana(String mail, Documento documento, String nombreYApellido, int edad, Genero genero, Direccion direccion, Contacto medioPredeterminado, ArrayList<Contacto> mediosDeContacto) {
        if(nombreYApellido==null) throw new RuntimeException();
        if(edad<=0) throw new RuntimeException();
        // if(direccion==null) throw new RuntimeException(); // Comentado por requerimiento del CSV
        if(genero==null) throw new RuntimeException();
        // if(medioPredeterminado==null) throw new RuntimeException(); // Comentado por requerimiento del CSV
        if(medioPredeterminado==null) {
            this.medioPredeterminado = new Contacto(mail, "mail");
        }
        super(mail, documento, mediosDeContacto);
        this.nombreYApellido = nombreYApellido;
        this.edad = edad;
        this.genero = genero;
        this.direccion = direccion;
        this.medioPredeterminado = medioPredeterminado;
    }

    public String getNombreYApellido() {
        return nombreYApellido;
    }

    public void setNombreYApellido(String nombreYApellido) {
        this.nombreYApellido = nombreYApellido;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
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

    public void setMedioPredeterminado(Contacto medioPredeterminado) {
        if (!this.getMediosDeContacto().contains(medioPredeterminado)){
            throw new RuntimeException(); //El medio de contacto no esta definido (usar codificacion o booleano, no devolver mensaje de error)
        }
        for(int i=0; i<this.getMediosDeContacto().size(); i++){
            if(mediosDeContacto.get(i).equals(medioPredeterminado)){
                Contacto temp = mediosDeContacto.get(0);
                mediosDeContacto.set(0, medioPredeterminado);
                mediosDeContacto.set(i, temp);
            }
        }
        this.medioPredeterminado = medioPredeterminado;
    }
}
