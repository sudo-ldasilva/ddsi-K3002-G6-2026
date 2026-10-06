package com.ddsi.donaciones.domain.Locacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"nombre", "ID_Provincia"})})
public class Ciudad{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length=25, nullable = false)
    @NotBlank
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "ID_Provincia", nullable = false)
    private Provincia provincia;


    public Ciudad() {
    }

    public Ciudad(Long id ,String nombre, Provincia provincia) {
        if(nombre==null) throw new UnprocessableEntityException();
        if(provincia==null) throw new UnprocessableEntityException();
        this.id = id;
        this.nombre = nombre;
        this.provincia = provincia;
    }


    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Provincia getProvincia() {
        return provincia;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setProvincia(Provincia provincia) {
        this.provincia = provincia;
    }


    public String ubicacionCompleta(){
        return this.nombre + ", " + this.provincia.ubicacionCompleta();
    }
}
