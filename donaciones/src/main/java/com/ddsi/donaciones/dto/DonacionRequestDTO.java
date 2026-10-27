package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class DonacionRequestDTO {
    private final DireccionDTO direccionDeposito;
    private final UUID donante; // mail
    private final String descripcion;
    private final List<BienDonadoDTO> bienes;
    private final LocalDate fecha;

    public DonacionRequestDTO(DireccionDTO direccionDeposito, UUID donante, String descripcion, List<BienDonadoDTO> bienes, LocalDate fecha) {
        this.direccionDeposito = direccionDeposito;
        this.donante = donante;
        this.descripcion = descripcion;
        this.bienes = bienes;
        this.fecha = fecha;
    }

    public DireccionDTO getDireccionDeposito() {
        return direccionDeposito;
    }

    public UUID getDonante() {
        return donante;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<BienDonadoDTO> getBienes() {
        return bienes;
    }

    public LocalDate getFecha() {
        return fecha;
    }
}
