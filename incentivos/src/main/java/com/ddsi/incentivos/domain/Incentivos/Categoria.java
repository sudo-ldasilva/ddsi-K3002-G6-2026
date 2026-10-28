package com.ddsi.incentivos.domain.Incentivos;

import java.util.List;

import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.errors.MisionNotFoundException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column
    private String nombre;

    @ManyToMany(cascade = CascadeType.ALL)
    private List<Mision> misionesACompletar;

    @OneToOne
    private Categoria categoriaSiguiente;

    public Categoria() { }
    public Categoria(String nombre, List<Mision> misionesACompletar, Categoria categoriaSiguiente) {
        this.nombre = nombre;
        this.misionesACompletar = misionesACompletar;
        this.categoriaSiguiente = categoriaSiguiente;
    }

    public Long getID() {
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

    public Categoria getSiguiente() {
        return categoriaSiguiente;
    }

    public String getNombre() {
        return this.nombre;
    }
}
