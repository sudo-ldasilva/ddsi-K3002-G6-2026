package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;

public interface AlgoritmoSeleccion {
    public Ranking generarRanking(DonacionIndependiente donacion) throws  Exception;
}
