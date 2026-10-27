package com.ddsi.donaciones.dto;

public class NecesidadBaseDTO {
    private final Long subcategoria;
    private final int cantidadNecesaria;

    public NecesidadBaseDTO(Long subcategoria, int cantidadNecesaria) {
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
