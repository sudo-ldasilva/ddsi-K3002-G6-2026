package com.ddsi.incentivos.domain.Donante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Table
@Entity
public class Contacto {
    @Id
    private Long id;

    @Column
    private String direccion;

    @Column
    private String tipoContacto;

    public Contacto() { }
    public Contacto(Long id, String direccion, String tipoContacto) {
        this.id = id;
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

    public void setId(Long id) {
        this.id = id;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setTipoContacto(String tipoContacto) {
        this.tipoContacto = tipoContacto;
    }
}
