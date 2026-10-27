package com.ddsi.donaciones.dto;

import java.util.List;

public class RankingDTO {
    private final String algoritmo;
    private final List<CampaniaNecesidadResponseDTO> necesidades;

    public RankingDTO(String algoritmo, List<CampaniaNecesidadResponseDTO> necesidades) {
        this.algoritmo = algoritmo;
        this.necesidades = necesidades;
    }

    public String getAlgoritmo() {return algoritmo;}
    public List<CampaniaNecesidadResponseDTO> getNecesidades() {return necesidades;}
}
