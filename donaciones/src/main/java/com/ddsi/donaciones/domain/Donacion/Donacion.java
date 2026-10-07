package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Locacion.Direccion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import com.ddsi.donaciones.domain.Donante.Donante;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table
public class Donacion {

    @Id
    private UUID uuid;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(
                    name = "callePrincipal",
                    column = @Column(name = "callePrincipalDeposito")
            ),
            @AttributeOverride(
                    name = "calleEntre1",
                    column = @Column(name = "calleEntre1Deposito")
            ),
            @AttributeOverride(
                    name = "calleEntre2",
                    column = @Column(name = "calleEntre2Deposito")
            ),
            @AttributeOverride(
                    name = "altura",
                    column = @Column(name = "alturaDeposito")
            ),
            @AttributeOverride(
                    name = "nroDepartamento",
                    column = @Column(name = "nroDepartamentoDeposito")
            )
    })
    @AssociationOverride(
            name = "ciudad",
            joinColumns =  @JoinColumn(name = "ciudadDeposito")
    )
    private Direccion direccionDeposito;

    @ManyToOne
    @JoinColumn(name = "ID_Donante", nullable = false)
    private Donante donante;

    @Column(length = 50, nullable = false)
    @NotBlank
    private String descripcion;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ID_Donacion",  nullable = false)
    private List<BienDonado> bienes = new ArrayList<>();

    @Column
    private boolean fueSegmentada;

    @Column(nullable = false)
    private LocalDate fecha;


    public Donacion() {
    }

    public Donacion(Direccion direccionDeposito, Donante donante, String descripcion, List<BienDonado> bienesDonados, LocalDate fecha) {
        if(donante==null) throw new UnprocessableEntityException();
        if(descripcion==null) throw new UnprocessableEntityException();
        if(bienesDonados.isEmpty()) throw new UnprocessableEntityException();
        if(fecha==null) throw new UnprocessableEntityException();
        this.uuid = UUID.randomUUID();
        this.direccionDeposito = direccionDeposito;
        this.donante = donante;
        this.descripcion = descripcion;
        this.bienes = bienesDonados;
        this.fueSegmentada = false;
        this.fecha = fecha;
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

    public List<BienDonado> getBienes(){
        return bienes;
    }

    public boolean getFueSegmentada() {
        return fueSegmentada;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }


    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setDireccionDeposito(Direccion direccionDeposito) {
        this.direccionDeposito = direccionDeposito;
    }

    public void setDonante(Donante donante){
        this.donante = donante;
    }

    public void setDescripcion(String descripcion){
        this.descripcion = descripcion;
    }

    public void setBienes(List<BienDonado> bienes){
        this.bienes = bienes;
    }

    public void setFueSegmentada(boolean segmentada) {
        this.fueSegmentada = segmentada;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }


    public void marcarSegmentada() {
        fueSegmentada = true;
    }

}
