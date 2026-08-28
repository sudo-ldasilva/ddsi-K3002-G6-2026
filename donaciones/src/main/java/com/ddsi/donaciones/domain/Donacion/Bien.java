package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.BienDTO;
import com.ddsi.donaciones.service.GestorCategorias;

public class Bien {
    private String descripcion;
    private String foto;
    private Subcategoria subcategoria;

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
            subcategoria
        );
    }

    public Bien(String descripcion, String foto, Subcategoria subcategoria) /*throws Exception*/ {
        // if(subcategoria==null) throw new Exception();
        // if(descripcion==null) throw new Exception();
        this.descripcion = descripcion;
        this.foto = foto;
        this.subcategoria = subcategoria;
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

    public BienDTO toDto() {
        return new BienDTO(
            descripcion,
            foto,
            subcategoria.toDto()
        );
    }
}
