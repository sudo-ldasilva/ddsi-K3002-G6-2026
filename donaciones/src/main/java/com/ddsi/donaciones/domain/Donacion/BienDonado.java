package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

@Entity
@Table
public class BienDonado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @Min(0)
    private int cantidad;

    @ManyToOne
    @JoinColumn(name = "ID_Bien", nullable = false)
    private Bien bien;


    public BienDonado() {
    }

    public BienDonado(int cantidad, Bien bien) {
        if(bien==null) throw new UnprocessableEntityException();
        if(cantidad<=0) throw new UnprocessableEntityException();
        this.cantidad = cantidad;
        this.bien = bien;
    }


    public Long getId() {
        return id;
    }

    public int getCantidad() {
        return cantidad;
    }

    public Bien getBien() {
        return bien;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public void setBien(Bien bien) {
        this.bien = bien;
    }


    public double pesoTotal() {
        return bien.getPeso() * cantidad;
    }

    public double volumenTotal() {
        return bien.getVolumen() * cantidad;
    }
}
