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

    public Donacion(DonacionDTO dto) throws DonanteNotFoundException, SubcategoriaNotFoundException {
        Donante donante = GestorDonantes.getInstance().getDonante(dto.getDonante());

        ArrayList<BienDonado> bienesDonados = new ArrayList<>();
        for (BienDonadoDTO b : dto.getBienes()) {
            bienesDonados.add(new BienDonado(b));
        }

        this(
            dto.getDireccionDeposito(),
            donante,
            dto.getDescripcion(),
            bienesDonados,
            dto.getFecha()
        );
    }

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

    public DonacionDTO toDto() {
    // public DonacionDTO(Direccion direccionDeposito, String donante, String descripcion, ArrayList<BienDonadoDTO> bienesDonados, Date fecha){
        return new DonacionDTO(
            direccionDeposito,
            donante.getMail(),
            descripcion,
            bienes.stream().map( b -> b.toDto() ).collect(Collectors.toCollection(ArrayList::new)),
            fecha
        );
    }
}
