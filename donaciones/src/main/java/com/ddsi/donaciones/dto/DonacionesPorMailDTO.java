package com.ddsi.donaciones.dto;

import java.util.List;

public class DonacionesPorMailDTO {
    private final String mailDonante;
    private final List<DonacionIndependienteIncentivosDTO> donaciones;

    public DonacionesPorMailDTO(String mailDonante, List<DonacionIndependienteIncentivosDTO> donaciones) {
        this.mailDonante = mailDonante;
        this.donaciones = donaciones;
    }

    public String getMailDonante() { return mailDonante; }
    public List<DonacionIndependienteIncentivosDTO> getDonaciones() { return donaciones; }
}
