package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.BienDTO;
import com.ddsi.donaciones.service.GestorCategorias;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;

public class Bien {
    private String descripcion;
    private String foto;
    private Subcategoria subcategoria;
    private double peso;
    private double volumen;

    public Bien(BienDTO dto) throws SubcategoriaNotFoundException {
        Subcategoria subcategoria = GestorCategorias.getInstance()
                                                    .getCategorias()
                                                    .stream()
                                                    .flatMap(c -> c.getSubcategorias().stream())
                                                    .filter(s -> s.getNombre().equals(dto.getSubcategoria().getNombre()))
                                                    .findFirst()
                                                    .orElse(null);

        if (subcategoria == null) throw new SubcategoriaNotFoundException();

        this(
            dto.getDescripcion(),
            dto.getFoto(),
            subcategoria,
            dto.getPeso(),
            dto.getVolumen()
        );
    }

    public Bien(String descripcion, String foto, Subcategoria subcategoria, double peso, double volumen) {
        if(subcategoria==null) throw new RuntimeException();
        if(descripcion==null) throw new RuntimeException();
        if(peso<=0) throw new RuntimeException();
        if(volumen<=0) throw new RuntimeException();
        this.descripcion = descripcion;
        this.foto = foto;
        this.subcategoria = subcategoria;
        this.peso = peso;
        this.volumen = volumen;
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

    public BienDTO toDto() {
        return new BienDTO(
            descripcion,
            foto,
            subcategoria.toDto(),
            peso,
            volumen
        );
    }
}
