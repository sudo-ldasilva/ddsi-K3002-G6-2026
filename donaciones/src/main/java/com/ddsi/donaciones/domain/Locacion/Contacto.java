package com.ddsi.donaciones.domain.Locacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;
import java.util.UUID;

//No puedo ponerle un embedded id directamente, entonces le pongo un id secuencial y la constraint unique
@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"direccion", "tipoContacto"})})
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length=30, nullable = false)
    @NotBlank
    private String direccion;

    @Column(length=10, nullable = false)
    @NotBlank
    private String tipoContacto;


    public Contacto() {
    }

    public Contacto(String direccion, String tipoContacto) {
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

    public String getTipoContacto() {
        return tipoContacto;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setTipoContacto(String tipoContacto) {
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
