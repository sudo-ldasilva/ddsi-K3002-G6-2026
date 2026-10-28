package com.ddsi.incentivos.dto;

import java.util.List;
import java.util.UUID;

public class DonacionesPorUUIDDTO {
    private UUID donante;
    private List<DonacionIndependienteDTO> donaciones;

    public DonacionesPorUUIDDTO(UUID donante, List<DonacionIndependienteDTO> donaciones) {
        this.donante = donante;
        this.donaciones = donaciones;
    }

    public UUID getDonante() { return donante; }
    public void setDonante(UUID donante) { this.donante = donante; }
    public List<DonacionIndependienteDTO> getDonaciones() { return donaciones; }
    public void setDonaciones(List<DonacionIndependienteDTO> donaciones) { this.donaciones = donaciones; }
}
