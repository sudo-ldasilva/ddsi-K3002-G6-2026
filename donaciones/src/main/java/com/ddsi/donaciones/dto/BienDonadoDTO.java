package com.ddsi.donaciones.dto;

import java.time.LocalDate;

public class BienDonadoDTO {
    private final int cantidad;
    private final Long bien;
    private final LocalDate fechaVencimiento;
    private final Boolean esUsado;
    private final String foto;

    public BienDonadoDTO(int cantidad, String foto, Long bien,  LocalDate fechaVencimiento, Boolean esUsado) {
        this.cantidad = cantidad;
        this.bien = bien;
        this.foto = foto;
        this.fechaVencimiento = fechaVencimiento;
        this.esUsado = esUsado;
    }

    public String getFoto() {
        return this.foto;
    }

    public int getCantidad() {
        return cantidad;
    }
    public Long getBien() {
        return bien;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public Boolean getEsUsado() {
        return esUsado;
    }
}
