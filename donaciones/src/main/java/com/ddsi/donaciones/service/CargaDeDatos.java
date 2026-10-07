package com.ddsi.donaciones.service;

import java.util.List;

import com.ddsi.donaciones.domain.Donante.Donante;

public interface CargaDeDatos {

    List<Donante> cargarDonantes(String origen);

    List<Donante> validarDatos(String origen);
}