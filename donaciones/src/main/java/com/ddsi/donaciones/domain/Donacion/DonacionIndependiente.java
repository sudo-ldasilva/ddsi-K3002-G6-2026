package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;

@Entity
@Table
public class DonacionIndependiente {
    @Id
    private UUID uuid;

    @Transient
    private Subcategoria subcategoria;

    @Transient
    private NecesidadIndividual necesidad;

    @Transient
    private Donacion donacion;

    @Transient
    private ArrayList<BienDonado> bienes;

    @Transient
    private ArrayList<EstadoDonacion> historialEstados;

    @Column
    private LocalDate fechaCreacion;

    @Transient
    private ComprobanteRecepcion comprobante;

    public DonacionIndependiente(Subcategoria subcategoria, NecesidadIndividual necesidad, Donacion donacion) {
        if(subcategoria==null) throw new RuntimeException();
        if(donacion==null) throw new RuntimeException();
        this.uuid = UUID.randomUUID();
        this.subcategoria = subcategoria;
        this.necesidad = necesidad;
        this.donacion = donacion;
        this.bienes = new ArrayList<>();
        this.fechaCreacion = LocalDate.now();

        this.historialEstados = new ArrayList<>();
        this.historialEstados.add(new EstadoDonacion(EstadoDeDonacion.EN_DEPOSITO, LocalDate.now()));
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public EstadoDonacion getEstadoActual() {
        return this.historialEstados.getLast();
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public NecesidadIndividual getNecesidad() {
        return necesidad;
    }

    public Donacion getDonacion() {
        return donacion;
    }

    public ArrayList<BienDonado> getBienes() {
        return bienes;
    }

    public LocalDate getFecha() {return fechaCreacion;}

    public void agregarBien(BienDonado bien){
        bienes.add(bien);
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setNecesidad(NecesidadIndividual necesidad) {
        this.necesidad = necesidad;
    }

    public void cambiarEstado(EstadoDonacion estado) {
        historialEstados.add(estado);
    }

    public ComprobanteRecepcion getComprobante() {
        return this.comprobante;
    }

    public void setComprobante(ComprobanteRecepcion comprobante) {
        this.comprobante = comprobante;
    }

    public void agregarFotoRecepcion(String foto) {
        comprobante.cargarFoto(foto);
    }

    public double pesoTotal() {
        return bienes.stream().mapToDouble(b -> b.pesoTotal()).sum();
    }

    public double volumenTotal() {
        return bienes.stream().mapToDouble(b -> b.volumenTotal()).sum();
    }

}
