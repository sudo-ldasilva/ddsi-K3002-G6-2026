package com.ddsi.incentivos.domain.Incentivos;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table
public class Ranking {
    @Id
    UUID uuid;

    @Column
    private int anio;

    @Column
    private int mes;

    @Transient
    private ArrayList<Donante> donantes;

    public Ranking(int año, int mes, ArrayList<Donante> donantes) {
        this.anio = año;
        this.mes = mes;
        this.donantes = donantes;
    }

    public int getAño() {
        return this.anio;
    }

    public int getMes() {
        return this.mes;
    }

    public ArrayList<Donante> getDonantes() {
        return this.donantes;
    }
}
