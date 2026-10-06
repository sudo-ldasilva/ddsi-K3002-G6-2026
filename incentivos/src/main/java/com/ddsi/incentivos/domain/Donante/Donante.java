package com.ddsi.incentivos.domain.Donante;

import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class Donante {
    @Id
    private String mail;

    @ManyToOne
    private Categoria categoriaActual;

    @Column
    private int indiceMisionActual;

    @OneToMany
    private List<Insignia> insignias;

    @Column
    private boolean mostrarInsignias;

    @OneToMany(cascade = CascadeType.ALL)
    private List<DonacionIndependiente> donaciones;

    public Donante() { }
    public Donante(String mail, Categoria categoriaActual, int indiceMisionActual, List<Insignia> insignias, boolean mostrarInsignias) {
        this.mail = mail;
        this.categoriaActual = categoriaActual;
        this.indiceMisionActual = indiceMisionActual;
        this.insignias = insignias;
        this.mostrarInsignias = mostrarInsignias;
        this.donaciones = new ArrayList<>();
    }

    public String getMail() {
        return this.mail;
    }

    public Mision getMisionActual() {
        return this.categoriaActual.getMision(indiceMisionActual);
    }

    public int getIndiceMisionActual() {
        return this.indiceMisionActual;
    }

    public void setDonaciones(List<DonacionIndependiente> donaciones) {
        this.donaciones = donaciones;
    }

    public List<DonacionIndependiente> getDonaciones() {
        return donaciones;
    }

    public void siguienteMision() { this.indiceMisionActual = this.indiceMisionActual + 1; }

    public Categoria getCategoriaActual() {
        return this.categoriaActual;
    }

    public boolean cambiarCategoria() {
        if (!categoriaActual.puedePasarASiguienteCategoria(this)) {
            return false; //No se puede pasar a la siguiente categoria (usar codificacion o booleano, no un string)
        }

        if(categoriaActual.getSiguiente() != null) {
            categoriaActual = categoriaActual.getSiguiente();
            indiceMisionActual = 0;
        }
        return true;
    }

    public List<Insignia> getInsignias() {
        return this.insignias;
    }

    public void agregarInsignia(Insignia insignia) {
        insignias.add(insignia);
    }

    public boolean mostrarInsignias() {
        return this.mostrarInsignias;
    }

    public void setMostrarInsignias() {
        this.mostrarInsignias = true;
    }
}
