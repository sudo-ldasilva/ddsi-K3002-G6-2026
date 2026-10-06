package com.ddsi.incentivos.dto;

import java.util.ArrayList;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;

public class DonacionesPorMailDTO {
    private String mailDonante;
    private ArrayList<DonacionIndependiente> donaciones;

    public DonacionesPorMailDTO(String mailDonante, ArrayList<DonacionIndependiente> donaciones) {
        this.mailDonante = mailDonante;
        this.donaciones = donaciones;
    }

    public String getMailDonante() { return mailDonante; }
    public void setMailDonante(String mailDonante) { this.mailDonante = mailDonante; }
    public ArrayList<DonacionIndependiente> getDonaciones() { return donaciones; }
    public void setDonaciones(ArrayList<DonacionIndependiente> donaciones) { this.donaciones = donaciones; }
}
