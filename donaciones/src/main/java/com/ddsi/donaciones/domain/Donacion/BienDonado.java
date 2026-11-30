package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoBien", discriminatorType = DiscriminatorType.STRING, length = 15)
@DiscriminatorValue("Normal")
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

    @Column
    private String foto;

    public BienDonado() {
    }

    public BienDonado(int cantidad, Bien bien, String foto) {
        if(bien==null) throw new UnprocessableEntityException();
        if(cantidad<=0) throw new UnprocessableEntityException();
        this.cantidad = cantidad;
        this.foto = foto;
        this.bien = bien;
    }


    public Long getId() {
        return id;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getFoto() {
        return foto;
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

    public void setFoto(String foto) {
        this.foto = foto;
    }

}
