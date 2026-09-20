package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;

import java.time.LocalDate;
import java.util.UUID;

public class DonacionIndependienteDTO {
    private UUID uuid;
    private SubcategoriaDTO subcategoria;
    private String mailDonante;
    private int cantidadBienes;
    private EstadoDeDonacion estadoActual;
    private LocalDate fecha;
    private ComprobanteRecepcion comprobante;
    private NecesidadIndividualDTO necesidad;
    private DonacionDTO donacion;

    public DonacionIndependienteDTO(UUID uuid, SubcategoriaDTO categoriaBien, String mailDonante, int cantidadBienes, EstadoDeDonacion estadoActual, LocalDate fecha, ComprobanteRecepcion comprobante, NecesidadIndividualDTO necesidad, DonacionDTO donacion) {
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

    public SubcategoriaDTO getSubcategoria() {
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

    public NecesidadIndividualDTO getNecesidad() {
        return necesidad;
    }

    public DonacionDTO getDonacion() {
        return donacion;
    }
}
