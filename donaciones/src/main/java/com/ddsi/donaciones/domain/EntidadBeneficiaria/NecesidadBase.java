package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

import java.util.UUID;

@Entity
@Table
public class NecesidadBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "ID_Subcategoria", nullable = false)
    private Subcategoria subcategoria;//que se necesita,ej)sillas,ropa,comida

    @Column(nullable = false)
    @Min(0)
    public int cantidadNecesaria;//cuanto se necesita


    public NecesidadBase() {
    }

    public NecesidadBase(Subcategoria subcategoria, int cantidadNecesaria) {
        if(subcategoria==null) throw new UnprocessableEntityException();
        if(cantidadNecesaria<=0) throw new UnprocessableEntityException();
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
    }


    public UUID getId() {
        return id;
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }


    public void setId(UUID id) {
        this.id = id;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        this.subcategoria = subcategoria;
    }

    public void setCantidadNecesaria(int cantidadNecesaria) {
        this.cantidadNecesaria = cantidadNecesaria;
    }

}
