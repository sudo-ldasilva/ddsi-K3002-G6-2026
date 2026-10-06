package com.ddsi.donaciones.domain.Donante;
import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import jakarta.validation.constraints.NotBlank;

@Entity
@DiscriminatorValue("Juridica")
public class PersonaJuridica extends Donante {

    @Column(length = 20, nullable = false)
    @NotBlank
    private String razonSocial;

    @Enumerated(EnumType.STRING)
    private TipoPersonaJuridica tipo;

    @Column(length = 20)
    private String rubro;

    @OneToMany(cascade = CascadeType.ALL,  orphanRemoval = true)
    @JoinColumn(name = "ID_Persona_Juridica")
    private List<Representante> representantes = new ArrayList<>();


    public PersonaJuridica() {
    }

    public PersonaJuridica(String mail, Documento documento, String razonSocial, TipoPersonaJuridica tipo, String rubro, List<Representante> representantes, List<Contacto> mediosDeContacto) {
        if(razonSocial==null) throw new UnprocessableEntityException();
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

    public List<Representante> getRepresentantes() {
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

    public void setRepresentantes(List<Representante> representantes) {
        this.representantes = representantes;
    }


    public void agregarRepresentante(Representante representante){
        this.representantes.add(representante);
    }

    public void quitarRepresentante(Representante representante){
        this.representantes.remove(representante);
    }
}
