package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table
public class Subcategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 20,  nullable = false)
    @NotBlank
    public String nombre;

    @Column(length = 10, nullable = false)
    @NotBlank
    public String unidadDeConteo;

    @ManyToOne
    @JoinColumn(name = "ID_Categoria", nullable = false)
    public Categoria categoria;

    @Column(nullable = false)
    public boolean activo;

    public Subcategoria() {
    }

    public Subcategoria(String nombre, String unidadDeConteo, Categoria categoria) {
        if(nombre==null) throw new UnprocessableEntityException();
        if(unidadDeConteo==null) throw new UnprocessableEntityException();
        if(categoria==null) throw new UnprocessableEntityException();
        this.nombre = nombre;
        this.unidadDeConteo = unidadDeConteo;
        this.categoria = categoria;
        this.activo = true;
    }

    public Long getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUnidadDeConteo() {
        return unidadDeConteo;
    }

    public boolean getActivo() {
        return activo;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setUnidadDeConteo(String unidadDeConteo) {
        this.unidadDeConteo = unidadDeConteo;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

}
