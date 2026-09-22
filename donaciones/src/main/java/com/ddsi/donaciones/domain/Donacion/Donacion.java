package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.dto.BienDonadoDTO;
import com.ddsi.donaciones.dto.DonacionDTO;
import com.ddsi.donaciones.errors.DonanteNotFoundException;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.service.GestorDonantes;

public class Donacion {
    private UUID uuid;
    private Direccion direccionDeposito;
    private Donante donante;
    private String descripcion;
    private ArrayList<BienDonado> bienes;
    private boolean fueSegmentada;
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
