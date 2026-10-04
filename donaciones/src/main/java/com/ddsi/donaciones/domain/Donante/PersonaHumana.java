package com.ddsi.donaciones.domain.Donante;

import java.util.List;

import com.ddsi.donaciones.domain.Locacion.Direccion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import com.ddsi.donaciones.domain.Locacion.Contacto;

@Entity
@DiscriminatorValue("Humana")
public class PersonaHumana extends Donante{

    @Column(length = 40)
    private String nombreYApellido;

    @Column
    private int edad;

    @Enumerated(EnumType.STRING)
    private Genero genero;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "ID_Direccion_Persona_Humana")
    private Direccion direccion;

    @OneToOne(cascade = CascadeType.MERGE, orphanRemoval = true)
    @JoinColumn(name = "ID_Contacto_Predeterminado")
    private Contacto medioPredeterminado;


    public PersonaHumana() { super(); }

    public PersonaHumana(String mail, Documento documento, String nombreYApellido, int edad, Genero genero, Direccion direccion, Contacto medioPredeterminado, List<Contacto> mediosDeContacto) {
        if(nombreYApellido==null || edad<=0 || genero==null) throw new UnprocessableEntityException();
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

    @Override
    public List<Contacto> getMediosDeContacto() {
        if(!mediosDeContacto.getFirst().equals(medioPredeterminado)) {
            mediosDeContacto.remove(medioPredeterminado); //Si el medio predeterminado no esta en la lista, no tira error, no hace nada
            mediosDeContacto.addFirst(medioPredeterminado);
        }
        return mediosDeContacto;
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

    public void setMedioPredeterminado(Contacto medioPredeterminado) {
        if (!this.getMediosDeContacto().contains(medioPredeterminado)){
            throw new UnprocessableEntityException(); //El medio de contacto no esta definido (usar codificacion o booleano, no devolver mensaje de error)
        }
        for(int i=0; i<this.getMediosDeContacto().size(); i++){
            if(mediosDeContacto.get(i).equals(medioPredeterminado)){
                Contacto temp = mediosDeContacto.getFirst();
                mediosDeContacto.set(0, medioPredeterminado);
                mediosDeContacto.set(i, temp);
            }
        }
        this.medioPredeterminado = medioPredeterminado;
    }

}
