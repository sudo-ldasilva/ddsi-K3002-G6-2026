package com.ddsi.incentivos.domain.Donante;

import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.errors.ContactoNotFoundException;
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
import java.util.UUID;

@Entity
@Table
public class Donante {
    @Id
    private UUID uuid;

    @ManyToOne
    private Categoria categoriaActual;

    @Column
    private int indiceMisionActual;

    @Column
    private int progresoActual;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Insignia> insignias;

    @Column
    private boolean mostrarInsignias;

    @OneToMany(cascade = CascadeType.ALL)
    private List<DonacionIndependiente> donaciones;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Contacto> contactos;

    public Donante() { }
    public Donante(UUID uuid, Categoria categoriaActual, int indiceMisionActual, List<Insignia> insignias, boolean mostrarInsignias) {
        this.uuid = uuid;
        this.categoriaActual = categoriaActual;
        this.indiceMisionActual = indiceMisionActual;
        this.insignias = insignias;
        this.mostrarInsignias = mostrarInsignias;
        this.donaciones = new ArrayList<>();
        this.contactos = new ArrayList<>();
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public void agregarcontacto(Contacto contacto) {
        contactos.add(contacto);
    }

    public void eliminarContacto(Long id) {
        if (!this.contactos.removeIf(c -> c.getId().equals(id))) throw new ContactoNotFoundException();
    }

    public Mision getMisionActual() {
        return this.categoriaActual.getMision(indiceMisionActual);
    }

    public boolean tieneMisionActual() {
        return this.categoriaActual != null && this.categoriaActual.tieneMision(indiceMisionActual);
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

    public void agregarDonaciones(List<DonacionIndependiente> nuevas) {
        this.donaciones.addAll(nuevas);
    }

    public void siguienteMision() {
        this.indiceMisionActual = this.indiceMisionActual + 1;
        this.progresoActual = 0;
    }

    public Categoria getCategoriaActual() {
        return this.categoriaActual;
    }

    public boolean cambiarCategoria() {
        if (categoriaActual == null || !categoriaActual.puedePasarASiguienteCategoria(this)) {
            return false; //No se puede pasar a la siguiente categoria (usar codificacion o booleano, no un string)
        }

        if(categoriaActual.getSiguiente() != null) {
            categoriaActual = categoriaActual.getSiguiente();
            indiceMisionActual = 0;
            progresoActual = 0;
        }
        return true;
    }

    public int getProgresoActual(){ return this.progresoActual;}

    public void setProgresoActual(int progresoActual) { this.progresoActual = progresoActual; }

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

    public List<Contacto> getContactos() {
        return this.contactos;
    }
}
