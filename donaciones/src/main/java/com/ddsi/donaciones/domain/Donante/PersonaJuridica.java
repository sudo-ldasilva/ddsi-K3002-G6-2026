package com.ddsi.donaciones.domain.Donante;
import java.util.ArrayList;

import jakarta.persistence.*;

import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Contacto;

@Entity
@DiscriminatorValue("Juridica")
public class PersonaJuridica extends Donante {

    @Column
    private String razonSocial;

    @Enumerated(EnumType.STRING)
    private TipoPersonaJuridica tipo;

    @Column
    private String rubro;

    @OneToMany
    @JoinColumn(name = "ID_Persona_Juridica")
    private ArrayList<Representante> representantes;


    public PersonaJuridica() {
    }

    public PersonaJuridica(String mail, Documento documento, String razonSocial, TipoPersonaJuridica tipo, String rubro, ArrayList<Representante> representantes, ArrayList<Contacto> mediosDeContacto) {
        if(razonSocial==null) throw new RuntimeException();
        // if(tipo==null) throw new RuntimeException(); // Comentado por requerimiento del CSV
        // if(rubro==null) throw new RuntimeException(); // Comentado por requerimiento del CSV
        super(mail, documento, mediosDeContacto);
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.rubro = rubro;
        this.representantes = representantes;
    }


    public String getRazonSocial() {
        return razonSocial;
    }

    public TipoPersonaJuridica getTipo() {
        return tipo;
    }

    public String getRubro() {
        return rubro;
    }

    public ArrayList<Representante> getRepresentantes() {
        return representantes;
    }


    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public void setTipo(TipoPersonaJuridica tipo) {
        this.tipo = tipo;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    public void setRepresentantes(ArrayList<Representante> representantes) {
        this.representantes = representantes;
    }


    public void agregarRepresentante(Representante representante){
        this.representantes.add(representante);
    }

    public void quitarRepresentante(Representante representante){
        this.representantes.remove(representante);
    }
}
