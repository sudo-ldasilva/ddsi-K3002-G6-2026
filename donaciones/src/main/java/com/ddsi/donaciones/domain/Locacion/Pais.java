package com.ddsi.donaciones.domain.Locacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

@Entity
@Table
public class Pais{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length=25, unique=true)
    private String nombre;


    public Pais() {
    }

    public Pais(Integer id, String nombre) {
        if(nombre==null) throw new UnprocessableEntityException();
        this.id = id;
        this.nombre = nombre;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre(){
        return this.nombre;
    }


    public void setId(Integer id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
