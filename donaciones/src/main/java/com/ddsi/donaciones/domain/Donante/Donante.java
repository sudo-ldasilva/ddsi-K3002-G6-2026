package com.ddsi.donaciones.domain.Donante;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoPersona", discriminatorType = DiscriminatorType.STRING, length = 10)
@Table
public abstract class Donante {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    protected UUID uuid;

    @Column(unique = true, length = 100, nullable = false)
    @NotBlank
    protected String mail;

    @OneToMany(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "ID_Donante")
    protected List<Contacto> mediosDeContacto = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ID_Documento",  nullable = false)
    protected Documento documento;

    @Column
    protected boolean activo;

    /** Fecha de alta como donante. Se completa sola al registrarlo (también en la carga por CSV). */
    @Column(name = "fecha_alta")
    protected LocalDate fechaAlta;

    protected Donante() { }

    protected Donante(String mail, Documento documento, List<Contacto> mediosDeContacto) {
        if(mail==null || mediosDeContacto.isEmpty()) throw new UnprocessableEntityException();
        if(documento==null) throw new UnprocessableEntityException();
        this.mail = mail;
        this.documento = documento;
        this.mediosDeContacto = mediosDeContacto;
        this.activo = true;
        this.fechaAlta = LocalDate.now();
    }


    @PrePersist
    protected void completarFechaAlta() {
        if (fechaAlta == null) fechaAlta = LocalDate.now();
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public UUID getId() {
        return uuid;
    }

    public String getMail() {
        return this.mail;
    }

    public boolean getActivo() {
        return this.activo;
    }

    public List<Contacto> getMediosDeContacto() {
        return mediosDeContacto;
    }

    public Documento getDocumento() {
        return this.documento;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public void setMediosDeContacto(List<Contacto> mediosDeContacto) {
        this.mediosDeContacto = mediosDeContacto;

        Contacto mailContacto = new Contacto(mail, TipoContacto.MAIL);
        if (!this.mediosDeContacto.contains(mailContacto)) {
            mediosDeContacto.add(mailContacto);
        }
    }

    public void setDocumento(Documento documento) {
        this.documento = documento;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void agregarContacto(Contacto contacto) {
        if (!this.mediosDeContacto.contains(contacto)) {
            this.mediosDeContacto.add(contacto);
        }
    }

    public void eliminarContacto(Contacto contacto) {
        this.mediosDeContacto.remove(contacto);
    }

    public boolean tieneContacto(Contacto contacto) {
        return mediosDeContacto.stream()
                .filter(c -> contacto.getTipoContacto() == c.getTipoContacto())
                .anyMatch(c -> c.getDireccion().equalsIgnoreCase(contacto.getDireccion()));
    }
}
