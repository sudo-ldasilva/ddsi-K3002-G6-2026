package com.ddsi.donaciones.dto;

import java.util.UUID;

public class NecesidadIndividualRequestDTO {
    private final Long subcategoria;//que se necesita,ej)sillas,ropa,comida
    private final int cantidadNecesaria;//cuanto se necesita

    public NecesidadIndividualRequestDTO(Long subcategoria, int cantidadNecesaria) {
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public Long getSubcategoria() {
        return subcategoria;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }
}
