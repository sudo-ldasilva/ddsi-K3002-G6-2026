package com.ddsi.donaciones.domain.Donante;
import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.dto.PersonaJuridicaDTO;
import com.ddsi.donaciones.domain.Representante.RepresentantePersonaJuridica;
import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Contacto;


public class PersonaJuridica extends Donante {
    private String razonSocial;
    private TipoPersonaJuridica tipo;
    private String rubro;
    private ArrayList<RepresentantePersonaJuridica> representantes;

    public PersonaJuridica(PersonaJuridicaDTO persona) {
        this(persona.getMail(), persona.getDocumento(), persona.getRazonSocial(), persona.getTipo(), persona.getRubro(), null, persona.getMediosDeContacto());
        ArrayList<RepresentantePersonaJuridica> representantes = persona.getRepresentantes().stream().map(r -> new RepresentantePersonaJuridica(r.getContacto(), this)).collect(Collectors.toCollection(ArrayList::new));
        this.setRepresentantes(representantes);
    }

    public PersonaJuridica(String mail, Documento documento, String razonSocial, TipoPersonaJuridica tipo, String rubro, ArrayList<RepresentantePersonaJuridica> representantes, ArrayList<Contacto> mediosDeContacto) {
        if(razonSocial==null) throw new RuntimeException();
        // if(tipo==null) throw new RuntimeException(); // Comentado por requerimiento del CSV
        // if(rubro==null) throw new RuntimeException(); // Comentado por requerimiento del CSV
        super(mail, documento, mediosDeContacto);
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.rubro = rubro;
        this.representantes = representantes;
    }

    public void setRepresentantes(ArrayList<RepresentantePersonaJuridica> representantes) {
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

    public ArrayList<RepresentantePersonaJuridica> getRepresentantes() {
        return representantes;
    }

    public void agregarRepresentante(RepresentantePersonaJuridica representante){
        this.representantes.add(representante);
    }

    public void quitarRepresentante(RepresentantePersonaJuridica representante){
        this.representantes.remove(representante);
    }

    @Override
    public PersonaJuridicaDTO toDTO() {
        ArrayList<Representante> representantesDTO = representantes.stream().map(r -> new Representante(r.getContacto())).collect(Collectors.toCollection(ArrayList::new));
        return new PersonaJuridicaDTO(mail, documento, razonSocial, tipo, rubro, mediosDeContacto, representantesDTO);
    }
}
