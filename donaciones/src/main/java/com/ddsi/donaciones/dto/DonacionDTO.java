package com.ddsi.donaciones.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Locacion.Direccion;

public class DonacionDTO {
    private final UUID uuid;
    private final Direccion direccionDeposito;
    private final String donante; // mail
    private final String descripcion;
    private final List<BienDonadoDTO> bienes;
    private final boolean fueSegmentada;
    private final LocalDate fecha;

    public DonacionDTO(UUID uuid ,Direccion direccionDeposito, String donante, String descripcion, List<BienDonadoDTO> bienesDonados, LocalDate fecha){
        this.uuid = uuid;
        this.direccionDeposito = direccionDeposito;
        this.donante = donante;
        this.descripcion = descripcion;
        this.bienes = bienesDonados;
        this.fueSegmentada = false;
        this.fecha = fecha;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public UUID getUUID() {
        return uuid;
    }

    public Direccion getDireccionDeposito(){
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
