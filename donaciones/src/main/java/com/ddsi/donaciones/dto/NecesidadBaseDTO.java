package com.ddsi.donaciones.dto;

public class NecesidadBaseDTO {
    private final String subcategoria;
    public final int cantidadNecesaria;

    public NecesidadBaseDTO(String subcategoria, int cantidadNecesaria) {
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public String getSubcategoria() {
        return subcategoria;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }
}
