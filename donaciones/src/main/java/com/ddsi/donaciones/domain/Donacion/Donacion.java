package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.donaciones.domain.Locacion.Direccion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.ddsi.donaciones.domain.Donante.Donante;

@Entity
@Table
public class Donacion {
    @Id
    private UUID uuid;

    @Transient
    private Direccion direccionDeposito;

    @Transient
    private Donante donante;

    @Column
    private String descripcion;

    @Transient
    private ArrayList<BienDonado> bienes;

    @Column
    private boolean fueSegmentada;

    @Column
    private LocalDate fecha;

    public Donacion(Direccion direccionDeposito, Donante donante, String descripcion, ArrayList<BienDonado> bienesDonados, LocalDate fecha) {
        if(donante==null) throw new RuntimeException();
        if(descripcion==null) throw new RuntimeException();
        if(bienesDonados.size()==0) throw new RuntimeException();
        if(fecha==null) throw new RuntimeException();
        this.uuid = UUID.randomUUID();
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

    public Donante getDonante(){
        return donante;
    }

    public String getDescripcion(){
        return descripcion;
    }

    public ArrayList<BienDonado> getBienes(){
        return bienes;
    }

    public boolean yaFueSegmentada() {
        return fueSegmentada;
    }

    public void marcarSegmentada() {
        fueSegmentada = true;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setFueSegmentada(boolean segmentada) {
        this.fueSegmentada = segmentada;
    }

    public void setDeposito(Direccion direccionDeposito){
        this.direccionDeposito = direccionDeposito;
    }

    public void setDonante(Donante donante){
        this.donante = donante;
    }

    public void setDescripcion(String descripcion){
        this.descripcion = descripcion;
    }

    public void setBienes(ArrayList<BienDonado> bienes){
        this.bienes = bienes;
    }

}
