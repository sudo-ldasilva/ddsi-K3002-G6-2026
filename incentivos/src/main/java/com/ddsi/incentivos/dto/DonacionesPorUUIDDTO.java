package com.ddsi.incentivos.dto;

import java.util.List;
import java.util.UUID;

public class DonacionesPorUUIDDTO {
    private final UUID donante;
    private final List<DonacionIndependienteDTO> donaciones;

    public DonacionesPorUUIDDTO(UUID donante, List<DonacionIndependienteDTO> donaciones) {
        this.donante = donante;
        this.donaciones = donaciones;
    }

    public UUID getDonante() { return donante; }
    public List<DonacionIndependienteDTO> getDonaciones() { return donaciones; }
}
