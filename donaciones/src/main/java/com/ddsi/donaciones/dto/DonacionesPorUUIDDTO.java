package com.ddsi.donaciones.dto;

import java.util.List;
import java.util.UUID;

public class DonacionesPorUUIDDTO {
    private final UUID donante;
    private final List<DonacionIndependienteIncentivosDTO> donaciones;

    public DonacionesPorUUIDDTO(UUID donante, List<DonacionIndependienteIncentivosDTO> donaciones) {
        this.donante = donante;
        this.donaciones = donaciones;
    }

    public UUID getDonante() { return donante; }
    public List<DonacionIndependienteIncentivosDTO> getDonaciones() { return donaciones; }
}
