package com.ddsi.donaciones.domain.Donante;

import java.util.ArrayList;

import com.ddsi.donaciones.dto.PersonaHumanaDTO;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Locacion.Contacto;

public class PersonaHumana extends Donante{
    private String nombreYApellido;
    private int edad;
    private Genero genero;
    private Direccion direccion;
    private Contacto medioPredeterminado;

    public PersonaHumana(String mail, Documento documento, String nombreYApellido, int edad, Genero genero, Direccion direccion, Contacto medioPredeterminado, ArrayList<Contacto> mediosDeContacto) /* throws Exception */ {
        // if(nombreYApellido==null) throw new Exception();
        // if(edad<=0) throw new Exception();
        // if(medioPredeterminado==null) throw new Exception();
        // if(direccion==null) throw new Exception();
        // if(genero==null) throw new Exception();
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

    public void setMedioPredeterminado(Contacto medioPredeterminado) throws Exception{
        if (!this.getMediosDeContacto().contains(medioPredeterminado)){
            throw new Exception(); //El medio de contacto no esta definido (usar codificacion o booleano, no devolver mensaje de error)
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

    @Override
    public PersonaHumanaDTO toDTO() {
        return new PersonaHumanaDTO(mail, documento, nombreYApellido, edad, genero, direccion, medioPredeterminado, mediosDeContacto);
    }
}
