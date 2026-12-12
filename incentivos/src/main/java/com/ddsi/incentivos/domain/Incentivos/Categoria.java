package com.ddsi.incentivos.domain.Incentivos;

import java.util.List;

import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.errors.MisionNotFoundException;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column
    private String nombre;

    @ManyToMany
    @JoinTable(
            name = "categoria_misiones",
            joinColumns = @JoinColumn(name = "categoria_id"),
            inverseJoinColumns = @JoinColumn(name = "mision_id")
    )
    @OrderColumn(name = "orden")
    private List<Mision> misionesACompletar;

    @OneToOne
    private Categoria categoriaSiguiente;

    public Categoria() { }
    public Categoria(String nombre, List<Mision> misionesACompletar, Categoria categoriaSiguiente) {
        this.nombre = nombre;
        this.misionesACompletar = misionesACompletar;
        this.categoriaSiguiente = categoriaSiguiente;
    }

    public Long getId() {
        return this.id;
    }

    // Las misiones se completan en orden, asi que se puede pasar de categoria una vez completada la ultima
    public boolean puedePasarASiguienteCategoria(Donante donante) {
        return donante.getIndiceMisionActual() >= misionesACompletar.size() && categoriaSiguiente != null;
    }

    public boolean tieneMision(int indice) {
        return indice >= 0 && indice < misionesACompletar.size();
    }

    public Mision getMision(int indice) throws MisionNotFoundException {
        if (!tieneMision(indice)) throw new MisionNotFoundException();
        return misionesACompletar.get(indice);
    }

    @JsonIgnore
    public Categoria getSiguiente() {
        return categoriaSiguiente;
    }

    // Expuestos en el JSON: el panel del donante arma la misión en curso con esta lista
    public List<Mision> getMisionesACompletar() {
        return misionesACompletar;
    }

    public Categoria getCategoriaSiguiente() {
        return categoriaSiguiente;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setMisionesACompletar(List<Mision> misionesACompletar) {
        this.misionesACompletar = misionesACompletar;
    }

    public void setCategoriaSiguiente(Categoria categoriaSiguiente) {
        this.categoriaSiguiente = categoriaSiguiente;
    }
}
