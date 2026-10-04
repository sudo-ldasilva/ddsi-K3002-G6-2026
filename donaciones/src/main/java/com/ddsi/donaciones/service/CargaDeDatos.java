package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.domain.Donante.Donante;

public interface CargaDeDatos {

    List<Donante> cargarDonantes(List<Donante> donantesActuales, String origen) throws Exception;

    List<Donante> validarDatos(List<Donante> donantesActuales, String origen) throws Exception;
}
