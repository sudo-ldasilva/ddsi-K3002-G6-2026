package com.ddsi.donaciones.dto;

import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class DonacionIndependienteDTO {
    private final UUID uuid;
    private final Long subcategoria;
    private final UUID donante;
    private final int cantidadBienes;
    private final EstadoDeDonacion estadoActual;
    private final LocalDate fecha;
    private final ComprobanteRecepcion comprobante;
    private final UUID necesidad;
    private final UUID donacion;
    private final List<Long> bienes;
    private final List<String> fotos;
    private final List<CambioDeEstadoDTO> historial;

    /** Un estado por el que pasó la donación y cuándo empezó (fecha y hora reales). */
    public record CambioDeEstadoDTO(EstadoDeDonacion estado, LocalDateTime fechaInicio) {
    }

    public DonacionIndependienteDTO(UUID uuid, Long subcategoriaBien, UUID donante, int cantidadBienes, EstadoDeDonacion estadoActual, LocalDate fecha, ComprobanteRecepcion comprobante, UUID necesidad, UUID donacion, List<Long> bienes, List<String> fotos) {
        this(uuid, subcategoriaBien, donante, cantidadBienes, estadoActual, fecha, comprobante, necesidad, donacion, bienes, fotos, List.of());
    }

    public DonacionIndependienteDTO(UUID uuid, Long subcategoriaBien, UUID donante, int cantidadBienes, EstadoDeDonacion estadoActual, LocalDate fecha, ComprobanteRecepcion comprobante, UUID necesidad, UUID donacion, List<Long> bienes, List<String> fotos, List<CambioDeEstadoDTO> historial) {
        this.uuid = uuid;
        this.subcategoria = subcategoriaBien;
        this.donante = donante;
        this.cantidadBienes = cantidadBienes;
        this.estadoActual = estadoActual;
        this.fecha = fecha;
        this.comprobante = comprobante;
        this.necesidad = necesidad;
        this.donacion = donacion;
        this.bienes = bienes;
        this.fotos = fotos == null ? List.of() : fotos;
        this.historial = historial == null ? List.of() : historial;
    }

    public List<CambioDeEstadoDTO> getHistorial() {
        return historial;
    }

    public UUID getUuid() {
        return uuid;
    }

    /** Links de las fotos de los bienes donados (vacía si ninguno tiene). */
    public List<String> getFotos() {
        return fotos;
    }

    public List<Long> getBienes() {
        return bienes;
    }

    public Long getSubcategoria() {
        return subcategoria;
    }

    public UUID getDonante() {
        return donante;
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

    public UUID getDonacion() {
        return donacion;
    }
}