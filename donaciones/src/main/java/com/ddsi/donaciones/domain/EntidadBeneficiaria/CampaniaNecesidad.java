package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Donacion.Subcategoria;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoCampania",  discriminatorType = DiscriminatorType.STRING, length = 20)
@Table
public abstract class CampaniaNecesidad {

    @Id
    private UUID uuid;

    @OneToMany(mappedBy = "campania", cascade = CascadeType.ALL)
    List<NecesidadIndividual> necesidades = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "ID_Entidad_Beneficiaria")
    EntidadBeneficiaria entidadBeneficiaria;

    @Column
    LocalDate fechaInicio;

    @Column(length=100)
    String descripcion;

    @Column
    boolean activo;


    protected CampaniaNecesidad() { }

    protected CampaniaNecesidad(EntidadBeneficiaria entidadBeneficiaria, String descripcion, List<NecesidadIndividual> necesidades, LocalDate fechaInicio, boolean activo) {
        if(descripcion==null) throw new UnprocessableEntityException();
        this.uuid = UUID.randomUUID();
        this.necesidades = necesidades;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.activo = activo;
    }

    //Getters
    public UUID getUuid() {
        return uuid;
    }

    public List<NecesidadIndividual> getNecesidades() {
        return necesidades;
    }

    public EntidadBeneficiaria getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isActivo() {
        return activo;
    }

    //Setters
    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setNecesidades(List<NecesidadIndividual> necesidades) {
        this.necesidades = necesidades;
    }

    public void setEntidadBeneficiaria(EntidadBeneficiaria entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    //Otros
    public boolean estaCubierta() {
        return necesidades.stream().allMatch(NecesidadIndividual::estaCubierta);
    }

    public void agregarNecesidad(NecesidadIndividual necesidad) {
        necesidades.add(necesidad);
    }

    public List<Subcategoria> getSubcategorias() {
        List<Subcategoria> list = new ArrayList<>();
        for (NecesidadIndividual necesidad : necesidades) {
            list.add(necesidad.getSubcategoria());
        }
        return list;
    }
    public boolean necesitaEstaSubcategoria(Subcategoria subcategoria) {
        return necesidades.stream().anyMatch(n -> !n.estaCubierta() && n.getSubcategoria().equals(subcategoria));
    }

}
