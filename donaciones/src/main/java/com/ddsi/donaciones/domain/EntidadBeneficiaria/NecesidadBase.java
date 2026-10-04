package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

@Entity
@Table
public class NecesidadBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ID_Subcategoria")
    private Subcategoria subcategoria;//que se necesita,ej)sillas,ropa,comida

    @Column
    public int cantidadNecesaria;//cuanto se necesita


    public NecesidadBase() {
    }

    public NecesidadBase(Subcategoria subcategoria, int cantidadNecesaria) {
        if(subcategoria==null) throw new UnprocessableEntityException();
        if(cantidadNecesaria<=0) throw new UnprocessableEntityException();
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
    }


    public Long getId() {
        return id;
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        this.subcategoria = subcategoria;
    }

    public void setCantidadNecesaria(int cantidadNecesaria) {
        this.cantidadNecesaria = cantidadNecesaria;
    }

}
