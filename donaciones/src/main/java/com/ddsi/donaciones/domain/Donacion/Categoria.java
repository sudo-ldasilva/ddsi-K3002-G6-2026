package com.ddsi.donaciones.domain.Donacion;
import java.util.ArrayList;

import jakarta.persistence.*;

@Entity
@Table
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;

    @OneToMany(mappedBy = "categoria")
    private ArrayList<Subcategoria> subcategorias;

    @Column
    private boolean esPerecedero;

    @Column
    private boolean esUsable;


    public Categoria() {
    }

    public Categoria(String nombre, ArrayList<Subcategoria> subcategorias, boolean esPerecedero, boolean esUsable) {
        if(nombre==null) throw new RuntimeException();
        this.nombre = nombre;
        this.subcategorias = subcategorias;
        this.esPerecedero = esPerecedero;
        this.esUsable = esUsable;
    }


    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<Subcategoria> getSubcategorias() {
        return subcategorias;
    }

    public boolean getEsPerecedero() {
        return this.esPerecedero;
    }

    public boolean getEsUsable() {
        return this.esUsable;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setEsPerecedero(boolean esPerecedero) {
        this.esPerecedero = esPerecedero;
    }

    public void setEsUsable(boolean esUsable) {
        this.esUsable = esUsable;
    }

    public void setSubcategorias(ArrayList<Subcategoria> subcategorias) {
        this.subcategorias = subcategorias;
    }

}
