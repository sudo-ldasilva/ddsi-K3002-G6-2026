package com.ddsi.incentivos.domain.Donante;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.errors.ContactoNotFoundException;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table
public class Donante {
    @Id
    private UUID uuid;

    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoriaActual;

    @Column
    private String nombre;

    @Column
    private int indiceMisionActual;

    @Column
    private int progresoActual;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_donante")
    private List<Insignia> insignias;

    @Column
    private boolean mostrarInsignias;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_donante")
    private List<DonacionIndependiente> donaciones;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id_donante")
    private List<Contacto> contactos;

    @Column
    private boolean activo;

    public Donante() { }
    public Donante(UUID uuid, String nombre, Categoria categoriaActual, int indiceMisionActual, List<Insignia> insignias) {
        if (uuid == null) throw new RuntimeException();
        this.uuid = uuid;
        this.nombre = nombre;
        this.categoriaActual = categoriaActual;
        this.indiceMisionActual = indiceMisionActual;
        this.insignias = insignias;
        this.mostrarInsignias = true;
        this.donaciones = new ArrayList<>();
        this.contactos = new ArrayList<>();
        this.activo = true;
    }

    @JsonProperty("uuid")
    public UUID getUUID() {
        return this.uuid;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void agregarContacto(Contacto contacto) {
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

    public void setMostrarInsignias(boolean  mostrarInsignias) {
        this.mostrarInsignias = mostrarInsignias;
    }

    public List<Contacto> getContactos() {
        return this.contactos;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
