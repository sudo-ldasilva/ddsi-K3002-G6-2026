package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.dto.NecesidadBaseDTO;

public class NecesidadBase {
    private Subcategoria subcategoria;//que se necesita,ej)sillas,ropa,comida
    public int cantidadNecesaria;//cuanto se necesita

    public NecesidadBase(NecesidadBaseDTO dto) {
        this(
            new Subcategoria(dto.getSubcategoria()),
            dto.getCantidadNecesaria()
        );
    }

    public NecesidadBase(Subcategoria subcategoria, int cantidadNecesaria) {
        if(subcategoria==null) throw new RuntimeException();
        if(cantidadNecesaria<=0) throw new RuntimeException();
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        this.subcategoria = subcategoria;
    }

    public void setCantidadNecesaria(int cantidadNecesaria) {
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public NecesidadBaseDTO toDto() {
        return new NecesidadBaseDTO(
            subcategoria.toDto(),
            cantidadNecesaria
        );
    }
}
