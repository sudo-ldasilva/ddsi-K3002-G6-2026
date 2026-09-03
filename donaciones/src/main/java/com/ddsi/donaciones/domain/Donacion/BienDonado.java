package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.BienDonadoDTO;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;

public class BienDonado {
    private int cantidad;
    private Bien bien;

    public BienDonado(BienDonadoDTO dto) throws SubcategoriaNotFoundException {
        this(dto.getCantidad(), new Bien(dto.getBien()));
    }

    public BienDonado(int cantidad, Bien bien) {
        if(bien==null) throw new RuntimeException();
        if(cantidad<=0) throw new RuntimeException();
        this.cantidad = cantidad;
        this.bien = bien;
    }

    public int getCantidad() {
        return cantidad;
    }
    public Bien getBien() {
        return bien;
    }

    public double pesoTotal() {
        return bien.getPeso() * cantidad;
    }

    public double volumenTotal() {
        return bien.getVolumen() * cantidad;
    }

    public BienDonadoDTO toDto() {
        return new BienDonadoDTO(
            cantidad,
            bien.toDto()
        );
    }
}
