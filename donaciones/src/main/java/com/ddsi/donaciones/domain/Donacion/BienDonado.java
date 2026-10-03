package com.ddsi.donaciones.domain.Donacion;

import jakarta.persistence.*;

@Entity
@Table
public class BienDonado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private int cantidad;

    @ManyToOne
    @JoinColumn(name = "ID_Bien")
    private Bien bien;


    public BienDonado() {
    }

    public BienDonado(int cantidad, Bien bien) {
        if(bien==null) throw new RuntimeException();
        if(cantidad<=0) throw new RuntimeException();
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
