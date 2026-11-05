package com.ddsi.frontend.model;

import java.util.List;

/**
 * Donaciones entregadas y si provienen del servicio real o de los datos de ejemplo
 * (cuando el servicio de donaciones no está disponible).
 */
public record ResultadoDonaciones(List<DonacionEntregada> donaciones, boolean datosDeDemostracion) {
}
