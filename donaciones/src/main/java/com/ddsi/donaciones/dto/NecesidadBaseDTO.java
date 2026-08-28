package com.ddsi.donaciones.dto;

public class NecesidadBaseDTO {
    private BienDTO bien;
    public int cantidadNecesaria;

    public NecesidadBaseDTO(BienDTO bien, int cantidadNecesaria) {
        this.bien = bien;
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public BienDTO getBien() {
        return bien;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }
}
