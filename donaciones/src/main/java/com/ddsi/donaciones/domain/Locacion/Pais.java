package com.ddsi.donaciones.domain.Locacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

@Entity
@Table
public class Pais{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(length=25)
    private String nombre;


    public Pais() {
    }

    public Pais(String nombre) {
        if(nombre==null) throw new UnprocessableEntityException();
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre(){
        return this.nombre;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
