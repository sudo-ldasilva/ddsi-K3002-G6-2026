package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;

import java.time.LocalDate;
import java.util.UUID;

public class DonacionIndependienteDTO {
    private final UUID uuid;
    private final SubcategoriaResponseDTO subcategoria;
    private final String mailDonante;
    private final int cantidadBienes;
    private final EstadoDeDonacion estadoActual;
    private final LocalDate fecha;
    private final ComprobanteRecepcion comprobante;
    private final UUID necesidad;
    private final DonacionDTO donacion;

    public DonacionIndependienteDTO(UUID uuid, SubcategoriaResponseDTO categoriaBien, String mailDonante, int cantidadBienes, EstadoDeDonacion estadoActual, LocalDate fecha, ComprobanteRecepcion comprobante, UUID necesidad, DonacionDTO donacion) {
        this.uuid = uuid;
        this.subcategoria = categoriaBien;
        this.mailDonante = mailDonante;
        this.cantidadBienes = cantidadBienes;
        this.estadoActual = estadoActual;
        this.fecha = fecha;
        this.comprobante = comprobante;
        this.necesidad = necesidad;
        this.donacion = donacion;
    }

    public UUID getUuid() {
        return uuid;
    }

    public SubcategoriaResponseDTO getSubcategoria() {
        return subcategoria;
    }

    public String getMailDonante() {
        return mailDonante;
    }

    public int getCantidadBienes() {
        return cantidadBienes;
    }

    public EstadoDeDonacion getEstadoActual() {
        return estadoActual;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public ComprobanteRecepcion getComprobante() {
        return comprobante;
    }

    public UUID getNecesidad() {
        return necesidad;
    }

    public DonacionDTO getDonacion() {
        return donacion;
    }
}
