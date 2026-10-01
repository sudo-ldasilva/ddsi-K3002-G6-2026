package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.util.ArrayList;
import java.util.UUID;
import java.util.function.ToIntFunction;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;

public class NecesidadIndividual {
    private UUID uuid;
    private Subcategoria subcategoria;//que se necesita,ej)sillas,ropa,comida
    public int cantidadNecesaria;//cuanto se necesita
    public ArrayList<DonacionIndependiente> donaciones;//las donaciones independientes que se van juntando para satisfacer
    public CampaniaNecesidad campania;

    public NecesidadIndividual(Subcategoria subcategoria, int cantidadNecesaria, CampaniaNecesidad campania) {
        if(subcategoria==null) throw new RuntimeException();
        // if(campania==null) throw new RuntimeException(); // Comentado para poder instanciarlo (hay interdependencia recursiva)
        if(cantidadNecesaria<=0) throw new RuntimeException();
        this.uuid = UUID.randomUUID();
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
        this.campania = campania;
        this.donaciones = new ArrayList<>();
    }

    public UUID getUuid() {
        return uuid;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }

    public CampaniaNecesidad getCampania() {
        return campania;
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public ArrayList<DonacionIndependiente> getDonaciones() {
        return donaciones;
    }

    public void setCampania(CampaniaNecesidad campania) {
        this.campania = campania;
    }

    public Boolean estaCubierta() {
        return this.getCantidadRecibida() >= cantidadNecesaria;
    }

    public int getCantidadRecibida() {
        ToIntFunction<DonacionIndependiente> funcionGetCantidadBienes
            = d -> d.getBienes().stream().mapToInt(b -> b.getCantidad()).sum();

        return donaciones.stream().mapToInt(funcionGetCantidadBienes).sum();
    }

    public void recibir(DonacionIndependiente donacion) {
        donaciones.add(donacion);
    }
    public void reiniciar(){this.donaciones.clear();}

}
