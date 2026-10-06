package com.ddsi.donaciones.domain.Locacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"nombre", "ID_Pais"})})
public class Provincia{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length=25, nullable = false)
    @NotBlank
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "ID_Pais", nullable = false)
    private Pais pais;


    public Provincia() {
    }

    public Provincia(Long id ,String nombre, Pais pais) {
        if(nombre==null) throw new UnprocessableEntityException();
        if(pais==null) throw new UnprocessableEntityException();
        this.id = id;
        this.nombre = nombre;
        this.pais = pais;
    }


    public Long getId() {
        return id;
    }

    public String getNombre(){
        return this.nombre;
    }

    public Pais getPais(){
        return this.pais;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPais(Pais pais) {
        this.pais = pais;
    }


    public String ubicacionCompleta(){
        return this.nombre + ", " + this.pais.getNombre();
    }
}
