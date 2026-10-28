package com.ddsi.incentivos.dto;

import java.time.LocalDate;
import java.util.UUID;

public class DonacionIndependienteDTO {
    private UUID uuid;
    private Long categoria;
    private UUID donante;
    private int cantidadBienes;
    private LocalDate fecha;

    public DonacionIndependienteDTO() { }
    public DonacionIndependienteDTO(UUID uuid, String categoriaBien, UUID donante, int cantidadBienes, LocalDate fecha, Long categoria) {
        this.uuid = uuid;
        this.categoria = categoria;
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
