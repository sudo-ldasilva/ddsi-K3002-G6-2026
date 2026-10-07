package com.ddsi.donaciones.service;

import java.util.List;

import com.ddsi.donaciones.domain.Donante.Donante;

public interface CargaDeDatos {

    ResultadoCarga cargarDonantes(String origen);

    ResultadoCarga validarDatos(String origen);
}