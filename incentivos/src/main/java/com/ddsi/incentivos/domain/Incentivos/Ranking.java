package com.ddsi.incentivos.domain.Incentivos;

import java.util.ArrayList;

import com.ddsi.incentivos.domain.Donante.Donante;

public class Ranking {
    private int año;
    private int mes;
    private ArrayList<Donante> donantes;

    public Ranking(int año, int mes, ArrayList<Donante> donantes) {
        this.año = año;
        this.mes = mes;
        this.donantes = donantes;
    }

    public int getAño() {
        return this.año;
    }

    public int getMes() {
        return this.mes;
    }

    public ArrayList<Donante> getDonantes() {
        return this.donantes;
    }
}
