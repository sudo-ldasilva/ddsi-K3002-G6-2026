package com.ddsi.donaciones.dto;

public class NecesidadBaseDTO {
    private SubcategoriaDTO subcategoria;
    public int cantidadNecesaria;

    public NecesidadBaseDTO(SubcategoriaDTO subcategoria, int cantidadNecesaria) {
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public SubcategoriaDTO getSubcategoria() {
        return subcategoria;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }
}
