package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoBien", discriminatorType = DiscriminatorType.STRING, length = 15)
@DiscriminatorValue("Normal")
@Table
public class Bien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50, nullable = false)
    @NotBlank
    private String descripcion;

    @Column
    private String foto;

    @ManyToOne
    @JoinColumn(name = "ID_Subcategoria", nullable = false)
    private Subcategoria subcategoria;

    @Column
    @Min(0)
    private double peso;

    @Column
    @Min(0)
    private double volumen;


    public Bien() {
    }

    public Bien(String descripcion, String foto, Subcategoria subcategoria, double peso, double volumen) {
        if(subcategoria==null) throw new UnprocessableEntityException();
        if(descripcion==null) throw new UnprocessableEntityException();
        if(peso<=0) throw new UnprocessableEntityException();
        if(volumen<=0) throw new UnprocessableEntityException();
        this.descripcion = descripcion;
        this.foto = foto;
        this.subcategoria = subcategoria;
        this.peso = peso;
        this.volumen = volumen;
    }


    public Long getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getFoto() {
        return foto;
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public double getPeso() {
        return peso;
    }

    public double getVolumen() {
        return volumen;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        this.subcategoria = subcategoria;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public void setVolumen(double volumen) {
        this.volumen = volumen;
    }

}
