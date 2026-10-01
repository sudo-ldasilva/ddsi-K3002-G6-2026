package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.util.ArrayList;

public class Ranking {

    private String algoritmo;
    private ArrayList<CampaniaNecesidad> campañas;

    public Ranking(String algoritmo, ArrayList<CampaniaNecesidad> campañas) {
        if (algoritmo==null || campañas==null) throw new RuntimeException();
        this.algoritmo = algoritmo;
        this.campañas = campañas;
    }

    public String getAlgoritmo() {return algoritmo;}
    public ArrayList<CampaniaNecesidad> getCampañas() {return campañas;}
}
