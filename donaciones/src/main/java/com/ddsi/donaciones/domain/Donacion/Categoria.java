package com.ddsi.donaciones.domain.Donacion;
import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 20, nullable = false)
    @NotBlank
    private String nombre;

    @OneToMany(mappedBy = "categoria")
    private List<Subcategoria> subcategorias = new ArrayList<>();

    @Column
    private boolean esPerecedero;

    @Column
    private boolean esUsable;

    @Column
    private boolean activo;

    public Categoria() {
    }

    public Categoria(String nombre, List<Subcategoria> subcategorias, boolean esPerecedero, boolean esUsable) {
        if(nombre==null) throw new UnprocessableEntityException();
        if(esPerecedero && esUsable) throw new UnprocessableEntityException();
        this.nombre = nombre;
        this.subcategorias = subcategorias;
        this.esPerecedero = esPerecedero;
        this.esUsable = esUsable;
        this.activo = true;
    }


    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Subcategoria> getSubcategorias() {
        return subcategorias;
    }

    public boolean getEsPerecedero() {
        return this.esPerecedero;
    }

    public boolean getEsUsable() {
        return this.esUsable;
    }

    public boolean getActivo() {
        return activo;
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

    public void setSubcategorias(List<Subcategoria> subcategorias) {
        this.subcategorias = subcategorias;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void agregarSubcategoria(Subcategoria subcategoria) {
        this.subcategorias.add(subcategoria);
    }
}
