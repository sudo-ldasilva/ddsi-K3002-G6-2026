package com.ddsi.donaciones.domain.Donante;
import java.util.ArrayList;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Contacto;

@Entity
public class PersonaJuridica extends Donante {
    @Column
    private String razonSocial;

    @Transient
    private TipoPersonaJuridica tipo;

    @Column
    private String rubro;

    @Transient
    private ArrayList<Representante> representantes;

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

    public void setRepresentantes(ArrayList<Representante> representantes) {
        this.representantes = representantes;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    public void setTipo(TipoPersonaJuridica tipo) {
        this.tipo = tipo;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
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

    public void agregarRepresentante(Representante representante){
        this.representantes.add(representante);
    }

    public void quitarRepresentante(Representante representante){
        this.representantes.remove(representante);
    }
}
