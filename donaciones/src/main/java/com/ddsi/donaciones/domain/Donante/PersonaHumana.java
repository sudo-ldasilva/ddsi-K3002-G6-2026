package com.ddsi.donaciones.domain.Donante;

import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.domain.Locacion.Direccion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@DiscriminatorValue("Humana")
public class PersonaHumana extends Donante{

    @Column(length = 40)
    @NotBlank
    private String nombreYApellido;

    @Min(0)
    @Column
    private Integer edad;

    @Enumerated(EnumType.STRING)
    private Genero genero;

    @ManyToOne
    private Direccion direccion;

    @OneToOne
    @JoinColumn(name = "ID_Contacto_Predeterminado")
    private Contacto medioPredeterminado;


    public PersonaHumana() { super(); }

    public PersonaHumana(String mail, Documento documento, String nombreYApellido, Integer edad, Genero genero, Direccion direccion, Contacto medioPredeterminado, List<Contacto> mediosDeContacto) {
        if(nombreYApellido==null || (edad != null && edad <= 0) || genero==null || !mediosDeContacto.contains(medioPredeterminado)) throw new UnprocessableEntityException();
        if(medioPredeterminado==null) {
            this.medioPredeterminado = new Contacto(mail, TipoContacto.MAIL);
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

    public Integer getEdad() {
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
        List<Contacto> mediosDeContactoCopia = new ArrayList<>(this.mediosDeContacto);
        if(!mediosDeContactoCopia.getFirst().equals(medioPredeterminado)) {
            mediosDeContactoCopia.remove(medioPredeterminado); //Si el medio predeterminado no esta en la lista, no tira error, no hace nada
            mediosDeContactoCopia.addFirst(medioPredeterminado);
        }
        return mediosDeContactoCopia;
    }

    public void setNombreYApellido(String nombreYApellido) {
        this.nombreYApellido = nombreYApellido;
    }

    public void setEdad(Integer edad) {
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
            mediosDeContacto.add(medioPredeterminado);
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
