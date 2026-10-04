package com.ddsi.donaciones.dto;

import java.util.List;

public class DonacionesPorMailDTO {
    private final String mailDonante;
    private final List<DonacionIndependienteDTO> donaciones;

    public DonacionesPorMailDTO(String mailDonante, List<DonacionIndependienteDTO> donaciones) {
        this.mailDonante = mailDonante;
        this.donaciones = donaciones;
    }

    public String getMailDonante() { return mailDonante; }
    public List<DonacionIndependienteDTO> getDonaciones() { return donaciones; }
}
