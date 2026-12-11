package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;

@Entity
@Table
public class DonacionIndependiente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @ManyToOne
    @JoinColumn(name = "ID_Subcategoria", nullable = false)
    private Subcategoria subcategoria;

    @ManyToOne
    @JoinColumn(name = "ID_Necesidad_Individual")
    private NecesidadIndividual necesidad;

    @ManyToOne
    @JoinColumn(name = "ID_Donacion", nullable = false)
    private Donacion donacion;

    @OneToMany
    @JoinColumn(name = "ID_Donacion_Independiente")
    private List<BienDonado> bienes = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "ID_Donacion_Independiente")
    @OrderBy("fechaInicio ASC")
    private List<EstadoDonacion> historialEstados = new ArrayList<>();

    @Column(nullable = false)
    private LocalDate fechaCreacion;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ID_Comprobante_Recepcion")
    private ComprobanteRecepcion comprobante;


    public DonacionIndependiente() {
    }

    public DonacionIndependiente(Subcategoria subcategoria, NecesidadIndividual necesidad, Donacion donacion) {
        if(subcategoria==null) throw new UnprocessableEntityException();
        if(donacion==null) throw new UnprocessableEntityException();
        this.subcategoria = subcategoria;
        this.necesidad = necesidad;
        this.donacion = donacion;
        this.bienes = new ArrayList<>();
        this.fechaCreacion = LocalDate.now();

        this.historialEstados = new ArrayList<>();
        this.historialEstados.add(new EstadoDonacion(EstadoDeDonacion.EN_DEPOSITO, LocalDateTime.now()));
    }


    public UUID getUuid() {
        return this.uuid;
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

    public List<BienDonado> getBienes() {
        return bienes;
    }

    public List<EstadoDonacion> getHistorialEstados() {
        return historialEstados;
    }

    public LocalDate getFechaCreacion() {return fechaCreacion;}

    public ComprobanteRecepcion getComprobante() {
        return this.comprobante;
    }


    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        this.subcategoria = subcategoria;
    }

    public void setNecesidad(NecesidadIndividual necesidad) {
        this.necesidad = necesidad;
    }

    public void setDonacion(Donacion donacion) {
        this.donacion = donacion;
    }

    public void setBienes(List<BienDonado> bienes) {
        this.bienes = bienes;
    }

    public void setHistorialEstados(List<EstadoDonacion> historialEstados) {
        this.historialEstados = historialEstados;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public void setComprobante(ComprobanteRecepcion comprobante) {
        this.comprobante = comprobante;
    }


    public void agregarBien(BienDonado bien){
        bienes.add(bien);
    }

    public void cambiarEstado(EstadoDonacion estado) {
        historialEstados.add(estado);
    }

    public void agregarFotoRecepcion(String foto) {
        comprobante.cargarFoto(foto);
    }

    /** Unidades donadas: suma las cantidades de los bienes (no cuenta cuántos bienes distintos hay). */
    public int cantidadTotal() {
        return bienes.stream().mapToInt(BienDonado::getCantidad).sum();
    }

    public double pesoTotal() {
        return bienes.stream().mapToDouble(BienDonado::pesoTotal).sum();
    }

    public double volumenTotal() {
        return bienes.stream().mapToDouble(BienDonado::volumenTotal).sum();
    }

    public EstadoDonacion getEstadoActual() {
        return this.historialEstados.getLast();
    }

}
