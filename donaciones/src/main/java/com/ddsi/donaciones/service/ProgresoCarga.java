package com.ddsi.donaciones.service;

/**
 * Aviso de avance de una carga masiva: cuántas unidades de trabajo se procesaron sobre el total.
 * El servicio lo invoca a medida que recorre el archivo para que el frontend muestre progreso real.
 */
@FunctionalInterface
public interface ProgresoCarga {

    void actualizar(int procesadas, int total);
}
