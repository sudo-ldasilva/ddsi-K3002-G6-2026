package com.ddsi.incentivos.domain.Incentivos;

import java.util.List;

import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.errors.MisionNotFoundException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table
public class Categoria {
    @Id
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

    public boolean puedePasarASiguienteCategoria(Donante donante) {
        return misionesACompletar.stream().allMatch( m -> m.misionCumplida(donante) != null) && categoriaSiguiente != null;
    }

    public Mision getMision(int indice) throws MisionNotFoundException {
        if (indice < 0 || indice >= misionesACompletar.size()) throw new MisionNotFoundException();
        return misionesACompletar.get(indice);
    }

    public Categoria getSiguiente() {
        return categoriaSiguiente;
    }

    public String getNombre() {
        return this.nombre;
    }
}
