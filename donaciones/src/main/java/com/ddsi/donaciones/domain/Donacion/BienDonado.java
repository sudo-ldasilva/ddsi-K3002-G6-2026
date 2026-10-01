package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.BienDonadoDTO;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

public class BienDonado {
    private int cantidad;
    private Bien bien;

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
}
