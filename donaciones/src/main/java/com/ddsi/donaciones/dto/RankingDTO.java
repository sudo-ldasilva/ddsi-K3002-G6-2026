package com.ddsi.donaciones.dto;

import java.util.List;

public class RankingDTO {
    private final String algoritmo;
    private final List<CampaniaNecesidadDTO> necesidades;

    public RankingDTO(String algoritmo, List<CampaniaNecesidadDTO> necesidades) {
        this.algoritmo = algoritmo;
        this.necesidades = necesidades;
    }

    public String getAlgoritmo() {return algoritmo;}
    public List<CampaniaNecesidadDTO> getNecesidades() {return necesidades;}
}
