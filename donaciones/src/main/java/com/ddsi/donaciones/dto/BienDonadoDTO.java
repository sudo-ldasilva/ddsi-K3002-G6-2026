package com.ddsi.donaciones.dto;

public class BienDonadoDTO {
    private final int cantidad;
    private final BienDTO bien;

    public BienDonadoDTO(int cantidad, BienDTO bien) {
        this.cantidad = cantidad;
        this.bien = bien;
    }

    public int getCantidad() {
        return cantidad;
    }
    public BienDTO getBien() {
        return bien;
    }
}
