package com.ddsi.donaciones.service;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.Donante.Donante;

public interface CargaDeDatos {

    ArrayList<Donante> cargarDonantes(ArrayList<Donante> donantesActuales, String origen) throws Exception;

    ArrayList<Donante> validarDatos(ArrayList<Donante> donantesActuales, String origen) throws Exception;
}
