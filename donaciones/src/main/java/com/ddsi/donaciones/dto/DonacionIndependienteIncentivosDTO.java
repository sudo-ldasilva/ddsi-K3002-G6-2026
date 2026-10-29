package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.UUID;

public class DonacionIndependienteIncentivosDTO {
    private final UUID uuid;
    private final Long categoria;
    private final UUID donante;
    private final int cantidadBienes;
    private final LocalDate fecha;

    public DonacionIndependienteIncentivosDTO(UUID uuid, Long categoriaBien, UUID donante, int cantidadBienes, LocalDate fecha) {
        this.uuid = uuid;
        this.categoria = categoriaBien;
        this.donante = donante;
        this.cantidadBienes = cantidadBienes;
        this.fecha = fecha;
    }

    public UUID getUuid() {
        return uuid;
    }

    public Long getCategoria() {
        return categoria;
    }

    public UUID getDonante() {
        return donante;
    }

    public int getCantidadBienes() {
        return cantidadBienes;
    }

    public LocalDate getFecha() {
        return fecha;
    }
}
