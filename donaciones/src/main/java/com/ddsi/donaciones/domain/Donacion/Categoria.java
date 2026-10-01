package com.ddsi.donaciones.domain.Donacion;
import java.util.ArrayList;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table
public class Categoria {
    @Id
    private String nombre;

    @Transient
    private ArrayList<Subcategoria> subcategorias;

    @Column
    private boolean esPerecedero;

    @Column
    private boolean esUsable;

    public Categoria(String nombre, ArrayList<Subcategoria> subcategorias, boolean esPerecedero, boolean esUsable) {
        if(nombre==null) throw new RuntimeException();
        this.nombre = nombre;
        this.subcategorias = subcategorias;
        this.esPerecedero = esPerecedero;
        this.esUsable = esUsable;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
    public ArrayList<Subcategoria> getSubcategorias() {
        return subcategorias;
    }

    public boolean esPerecedero() {
        return this.esPerecedero;
    }
    public void setPerecedero(boolean esPerecedero) {
        this.esPerecedero = esPerecedero;
    }

    public boolean esUsable() {
        return this.esUsable;
    }
    public void setUsable(boolean esUsable) {
        this.esUsable = esUsable;
    }

    public void setSubcategorias(ArrayList<Subcategoria> subcategorias) {
        this.subcategorias = subcategorias;
    }
}
