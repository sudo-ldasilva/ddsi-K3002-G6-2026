package com.ddsi.donaciones.service;

public interface CargaDeDatos {

    ResultadoCarga cargarDonantes(String origen);

    ResultadoCarga validarDatos(String origen);

    /** Igual que {@link #cargarDonantes(String)} pero avisando el avance fila por fila. */
    ResultadoCarga cargarDonantes(String origen, ProgresoCarga progreso);

    /** Igual que {@link #validarDatos(String)} pero avisando el avance fila por fila. */
    ResultadoCarga validarDatos(String origen, ProgresoCarga progreso);
}
