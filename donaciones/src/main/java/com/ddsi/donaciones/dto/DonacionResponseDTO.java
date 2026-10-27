package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class DonacionResponseDTO {
    private final UUID uuid;
    private final DireccionDTO direccionDeposito;
    private final String donante; // mail
    private final String descripcion;
    private final List<BienDonadoDTO> bienes;
    private final boolean fueSegmentada;
    private final LocalDate fecha;

    public DonacionResponseDTO(UUID uuid, DireccionDTO direccionDeposito, String donante, String descripcion, List<BienDonadoDTO> bienes, LocalDate fecha){
        this.uuid = uuid;
        this.direccionDeposito = direccionDeposito;
        this.donante = donante;
        this.descripcion = descripcion;
        this.bienes = bienes;
        this.fueSegmentada = false;
        this.fecha = fecha;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public UUID getUUID() {
        return uuid;
    }

    public DireccionDTO getDireccionDeposito(){
        return direccionDeposito;
    }

    public String getDonante(){
        return donante;
    }

    public String getDescripcion(){
        return descripcion;
    }

    public List<BienDonadoDTO> getBienes(){
        return bienes;
    }

    public boolean yaFueSegmentada() {
        return fueSegmentada;
    }
}
