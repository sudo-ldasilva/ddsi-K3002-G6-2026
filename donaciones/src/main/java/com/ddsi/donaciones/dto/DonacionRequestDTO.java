package com.ddsi.donaciones.dto;

import java.util.List;
import java.util.UUID;

public class DonacionRequestDTO {
    private final DireccionRequestDTO direccionDeposito;
    private final UUID donante;
    private final String descripcion;
    private final List<BienDonadoDTO> bienes;

    public DonacionRequestDTO(DireccionRequestDTO direccionDeposito, UUID donante, String descripcion, List<BienDonadoDTO> bienes) {
        this.direccionDeposito = direccionDeposito;
        this.donante = donante;
        this.descripcion = descripcion;
        this.bienes = bienes;
    }

    public DireccionRequestDTO getDireccionDeposito() {
        return direccionDeposito;
    }

    public UUID getDonante() {
        return donante;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<BienDonadoDTO> getBienes() {
        return bienes;
    }
}
