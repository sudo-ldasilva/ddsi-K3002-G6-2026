package com.ddsi.incentivos.domain.Donante;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table
public class DonacionIndependiente {
    @Id
    private UUID uuid;

    @Column
    private String categoriaBien;

    @Column
    private String mailDonante;

    @Column
    private int cantidadBienes;

    @Column
    private boolean entregada;

    @Column
    private LocalDate fecha;

    public DonacionIndependiente() { }
    public DonacionIndependiente(UUID uuid, String categoriaBien, String mailDonante, int cantidadBienes, boolean entregada, LocalDate fecha) {
        this.uuid = uuid;
        this.categoriaBien = categoriaBien;
        this.mailDonante = mailDonante;
        this.cantidadBienes = cantidadBienes;
        this.entregada = entregada;
        this.fecha = fecha;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getCategoriaBien() {
        return categoriaBien;
    }

    public void setCategoriaBien(String categoriaBien) {
        this.categoriaBien = categoriaBien;
    }

    public String getMailDonante() {
        return mailDonante;
    }

    public void setMailDonante(String mailDonante) {
        this.mailDonante = mailDonante;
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
