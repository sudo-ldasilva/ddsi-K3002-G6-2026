package com.ddsi.incentivos.domain.Donante;

import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.services.DonacionesService;

import java.util.ArrayList;

public class Donante {
    private String mail;
    private Categoria categoriaActual;
    private int indiceMisionActual;
    private ArrayList<Insignia> insignias;
    private boolean mostrarInsignias;

    public Donante(String mail, Categoria categoriaActual, int indiceMisionActual, ArrayList<Insignia> insignias, boolean mostrarInsignias) {
        this.mail = mail;
        this.categoriaActual = categoriaActual;
        this.indiceMisionActual = indiceMisionActual;
        this.insignias = insignias;
        this.mostrarInsignias = mostrarInsignias;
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

    public ArrayList<DonacionIndependienteDTO> getDonaciones() {
        DonacionesService donacionesService = new DonacionesService();
        ArrayList<DonacionIndependienteDTO> ds = donacionesService.getDonaciones(mail);
        System.out.println("Ds: " + ds.size());
        return ds;
    }

    public void siguienteMision() { this.indiceMisionActual = this.indiceMisionActual + 1; }

    public Categoria getCategoriaActual() {
        return this.categoriaActual;
    }

    public void cambiarCategoria(ArrayList<DonacionIndependienteDTO> donaciones) throws Exception {
        if (!categoriaActual.puedePasarASiguienteCategoria(this, donaciones)) {
            throw new Exception(); //No se puede pasar a la siguiente categoria (usar codificacion o booleano, no un string)
        }

        if(categoriaActual.getSiguiente() != null) {
            categoriaActual = categoriaActual.getSiguiente();
            indiceMisionActual = 0;
        }
    }

    public ArrayList<Insignia> getInsignias() {
        return this.insignias;
    }

    public void agregarInsignia(Insignia insignia) {
        insignias.add(insignia);
    }

    public ArrayList<Contacto> getMedioDeContacto() {
        DonacionesService donacionesService = new DonacionesService();
        return donacionesService.getMediosDeContacto(mail);
    }

    public boolean mostrarInsignias() {
        return this.mostrarInsignias;
    }

    public void setMostrarInsignias() {
        this.mostrarInsignias = true;
    }
}
