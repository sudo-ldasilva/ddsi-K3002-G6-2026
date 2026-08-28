package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.dto.BienDonadoDTO;

public class BienDonado {
    private int cantidad;
    private Bien bien;

    public BienDonado(BienDonadoDTO dto) throws Exception {
        this(dto.getCantidad(), new Bien(dto.getBien()));
    }

    public BienDonado(int cantidad, Bien bien) /*throws Exception*/ {
        // if(bien==null) throw new Exception();
        // if(cantidad<=0) throw new Exception();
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
