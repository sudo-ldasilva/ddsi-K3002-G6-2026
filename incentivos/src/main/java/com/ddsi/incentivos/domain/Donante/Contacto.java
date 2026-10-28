package com.ddsi.incentivos.domain.Donante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Table
@Entity
public class Contacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String direccion;

    @Column
    private String tipoContacto;

    public Contacto() { }
    public Contacto(String direccion, String tipoContacto) {
        this.direccion = direccion;
        this.tipoContacto = tipoContacto;
    }


    public Long getId() {
        return this.id;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTipoContacto() {
        return tipoContacto;
    }
}
