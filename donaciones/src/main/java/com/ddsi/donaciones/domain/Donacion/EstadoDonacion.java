package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoEstado", discriminatorType =  DiscriminatorType.INTEGER)
@DiscriminatorValue("0")
@Table
public class EstadoDonacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Enumerated(EnumType.STRING)
    protected EstadoDeDonacion estado;

    @Column
    protected LocalDate fechaInicio ;


    public EstadoDonacion() {
    }

    public EstadoDonacion(EstadoDeDonacion estado, LocalDate fechaInicio) {
        if(estado==null) throw new UnprocessableEntityException();
        if(fechaInicio==null) throw new UnprocessableEntityException();
        this.estado = estado;
        this.fechaInicio = fechaInicio;
    }


    public Long getId() {
        return id;
    }

    public EstadoDeDonacion getEstado() {
        return estado;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setEstado(EstadoDeDonacion estado) {
        this.estado = estado;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

}
