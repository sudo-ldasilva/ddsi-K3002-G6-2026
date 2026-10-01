package com.ddsi.donaciones.domain.Donante;

import com.ddsi.donaciones.domain.Locacion.Contacto;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.util.ArrayList;

@Entity
@Table
public abstract class Donante {
    @Id
    protected String mail;

    @Transient
    protected ArrayList<Contacto> mediosDeContacto;

    @Transient
    protected Documento documento;

    public Donante() { }

    public Donante(String mail, Documento documento, ArrayList<Contacto> mediosDeContacto) {
        if(mail==null) throw new RuntimeException();
        if(documento==null) throw new RuntimeException();
        this.mail = mail;
        this.documento = documento;

        setMediosDeContacto(mediosDeContacto);
    }

    public String getMail() {
        return this.mail;
    }

    public ArrayList<Contacto> getMediosDeContacto() {
        return mediosDeContacto;
    }

    public void agregarContacto(Contacto contacto) {
        if (!this.mediosDeContacto.contains(contacto)) {
            this.mediosDeContacto.add(contacto);
        }
    }

    public void eliminarContacto(Contacto contacto) {
        this.mediosDeContacto.remove(contacto);
    }

    public void setMediosDeContacto(ArrayList<Contacto> mediosDeContacto) {
        this.mediosDeContacto = mediosDeContacto;

        Contacto mailContacto = new Contacto(mail, "mail");
        if (!this.mediosDeContacto.contains(mailContacto)) {
            mediosDeContacto.add(mailContacto);
        }
    }

    public void setDocumento(Documento documento) {
        this.documento = documento;
    }

    public Documento getDocumento() {
        return this.documento;
    }

    public boolean tieneContacto(Contacto contacto) {
        return mediosDeContacto.stream()
                .filter(c -> contacto.getTipoContacto().equalsIgnoreCase(c.getTipoContacto()))
                .anyMatch(c -> c.getDireccion().equalsIgnoreCase(contacto.getDireccion()));
    }
}
