package com.ddsi.incentivos.domain.Donante;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table
public class DonacionIndependiente {
    @Id
    private UUID uuid;

    @ManyToOne
    private Donante donante;

    @Column
    private Long categoriaBien;

    @Column
    private int cantidadBienes;

    @Column
    private boolean entregada;

    @Column
    private LocalDate fecha;

    public DonacionIndependiente() { }
    public DonacionIndependiente(UUID uuid, Long categoriaBien, Donante donante, int cantidadBienes, boolean entregada, LocalDate fecha) {
        this.uuid = uuid;
        this.categoriaBien = categoriaBien;
        this.donante = donante;
        this.cantidadBienes = cantidadBienes;
        this.entregada = entregada;
        this.fecha = fecha;
    }

    public UUID getUuid() {
        return uuid;
    }

    public Long getCategoriaBien() {
        return categoriaBien;
    }

    public void setCategoriaBien(Long categoriaBien) {
        this.categoriaBien = categoriaBien;
    }

    public Donante getDonante() {
        return donante;
    }

    public void setDonante(Donante donante) {
        this.donante = donante;
    }

    public int getCantidadBienes() {
        return cantidadBienes;
    }

    public void setCantidadBienes(int cantidadBienes) {
        this.cantidadBienes = cantidadBienes;
    }

    public boolean getEntregada() {
        return entregada;
    }

    public void setEntregada(boolean entregada) {
        this.entregada = entregada;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}
