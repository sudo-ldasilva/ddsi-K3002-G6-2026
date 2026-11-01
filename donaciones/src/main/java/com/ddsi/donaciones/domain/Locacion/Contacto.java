package com.ddsi.donaciones.domain.Locacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

@Entity
@Table
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String direccion;

    @Enumerated(EnumType.STRING)
    private TipoContacto tipoContacto;

    public Contacto() {
    }

    public Contacto(String direccion, TipoContacto tipoContacto) {
        if(direccion==null) throw new UnprocessableEntityException();
        if(tipoContacto==null) throw new UnprocessableEntityException();
        this.direccion = direccion;
        this.tipoContacto = tipoContacto;
    }


    public Long getId() {
        return id;
    }

    public String getDireccion() {
        return direccion;
    }

    public TipoContacto getTipoContacto() {
        return tipoContacto;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setTipoContacto(TipoContacto tipoContacto) {
        this.tipoContacto = tipoContacto;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Contacto contacto = (Contacto) o;

        return Objects.equals(direccion, contacto.direccion)
                && Objects.equals(tipoContacto, contacto.tipoContacto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(direccion, tipoContacto);
    }
}
