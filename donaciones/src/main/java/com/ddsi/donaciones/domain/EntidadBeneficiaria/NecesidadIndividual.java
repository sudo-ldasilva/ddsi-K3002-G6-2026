package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.ToIntFunction;

import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

@Entity
@Table
public class NecesidadIndividual {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @ManyToOne
    @JoinColumn(name = "ID_Subcategoria", nullable = false)
    private Subcategoria subcategoria;//que se necesita,ej)sillas,ropa,comida

    @Column(nullable = false)
    @Min(0)
    private int cantidadNecesaria;//cuanto se necesita

    @OneToMany(mappedBy = "necesidad")
    private List<DonacionIndependiente> donaciones = new ArrayList<>();//las donaciones independientes que se van juntando para satisfacer

    @ManyToOne
    @JoinColumn(name = "ID_Campania_Necesidad", nullable = false)
    private CampaniaNecesidad campania;


    public NecesidadIndividual() {
    }

    public NecesidadIndividual(Subcategoria subcategoria, int cantidadNecesaria, CampaniaNecesidad campania) {
        if(subcategoria==null) throw new UnprocessableEntityException();
        if(cantidadNecesaria<=0) throw new UnprocessableEntityException();
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
        this.campania = campania;
        this.donaciones = new ArrayList<>();
    }


    public UUID getUuid() {
        return uuid;
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }

    public List<DonacionIndependiente> getDonaciones() {
        return donaciones;
    }

    public CampaniaNecesidad getCampania() {
        return campania;
    }


    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        this.subcategoria = subcategoria;
    }

    public void setCantidadNecesaria(int cantidadNecesaria) {
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public void setDonaciones(List<DonacionIndependiente> donaciones) {
        this.donaciones = donaciones;
    }

    public void setCampania(CampaniaNecesidad campania) {
        this.campania = campania;
    }


    public Boolean estaCubierta() {
        return this.getCantidadRecibida() >= cantidadNecesaria;
    }

    public int getCantidadRecibida() {
        ToIntFunction<DonacionIndependiente> funcionGetCantidadBienes
            = d -> d.getBienes().stream().mapToInt(BienDonado::getCantidad).sum();

        return donaciones.stream().mapToInt(funcionGetCantidadBienes).sum();
    }

    public void recibir(DonacionIndependiente donacion) {
        donaciones.add(donacion);
    }

}
