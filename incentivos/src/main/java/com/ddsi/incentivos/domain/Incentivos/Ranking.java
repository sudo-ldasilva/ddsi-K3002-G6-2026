package com.ddsi.incentivos.domain.Incentivos;

import java.util.List;
import java.util.UUID;

import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table
public class Ranking {
    @Id
    UUID uuid;

    @Column
    private int anio;

    @Column
    private int mes;

    // TODO No se persiste el orden
    @ManyToMany
    private List<Donante> donantes;

    public Ranking() { }
    public Ranking(int año, int mes, List<Donante> donantes) {
        this.uuid = UUID.randomUUID();
        this.anio = año;
        this.mes = mes;
        this.donantes = donantes;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public int getAño() {
        return this.anio;
    }

    public int getMes() {
        return this.mes;
    }

    public List<Donante> getDonantes() {
        return this.donantes;
    }
}
