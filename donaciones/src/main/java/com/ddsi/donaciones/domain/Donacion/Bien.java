package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.BienDTO;
import com.ddsi.donaciones.service.GestorCategorias;

public class Bien {
    private String descripcion;
    private String foto;
    private Subcategoria subcategoria;
    private double peso;
    private double volumen;

    public Bien(BienDTO dto) throws Exception {
        Subcategoria subcategoria = GestorCategorias.getInstance()
                                                    .getCategorias()
                                                    .stream()
                                                    .flatMap(c -> c.getSubcategorias().stream())
                                                    .filter(s -> s.getNombre().equals(dto.getSubcategoria().getNombre()))
                                                    .findFirst()
                                                    .orElse(null);

        if (subcategoria == null) throw new Exception();

        this(
            dto.getDescripcion(),
            dto.getFoto(),
            subcategoria,
            dto.getPeso(),
            dto.getVolumen()
        );
    }

    public Bien(String descripcion, String foto, Subcategoria subcategoria, double peso, double volumen) throws Exception {
        if(subcategoria==null) throw new Exception();
        if(descripcion==null) throw new Exception();
        if(peso<=0) throw new Exception();
        if(volumen<=0) throw new Exception();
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
