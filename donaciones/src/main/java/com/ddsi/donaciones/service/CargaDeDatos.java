package com.ddsi.donaciones.service;

public interface CargaDeDatos {

    ResultadoCarga cargarDonantes(String origen);

    ResultadoCarga validarDatos(String origen);
}
