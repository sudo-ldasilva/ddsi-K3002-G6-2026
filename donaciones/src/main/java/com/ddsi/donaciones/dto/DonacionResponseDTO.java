package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class DonacionResponseDTO {
    private final UUID uuid;
    private final UUID direccionDeposito;
    private final UUID donante; // mail
    private final String descripcion;
    private final List<BienDonadoDTO> bienes;
    private final boolean fueSegmentada;
    private final LocalDate fecha;

    public DonacionResponseDTO(UUID uuid, UUID direccionDeposito, UUID donante, String descripcion, List<BienDonadoDTO> bienes, LocalDate fecha, boolean fueSegmentada){
        this.uuid = uuid;
        this.direccionDeposito = direccionDeposito;
        this.donante = donante;
        this.descripcion = descripcion;
        this.bienes = bienes;
        this.fueSegmentada = fueSegmentada;
        this.fecha = fecha;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public UUID getUuid() {
        return uuid;
    }

    public UUID getDireccionDeposito(){
        return direccionDeposito;
    }

    public UUID getDonante(){
        return donante;
    }

    public String getDescripcion(){
        return descripcion;
    }

    public List<BienDonadoDTO> getBienes(){
        return bienes;
    }

    public boolean getFueSegmentada() {
        return fueSegmentada;
    }
}
