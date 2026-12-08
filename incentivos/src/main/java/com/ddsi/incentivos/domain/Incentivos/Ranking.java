package com.ddsi.incentivos.domain.Incentivos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.*;

@Entity
@Table
public class Ranking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column
    private int anio;

    @Column
    private int mes;

    @ManyToMany
    @JoinTable(
            name = "ranking_donante",
            joinColumns = @JoinColumn(name = "ranking_uuid"),
            inverseJoinColumns = @JoinColumn(name = "donante_id")
    )
    @OrderColumn(name = "posicion")
    private List<Donante> donantes;

    public Ranking() { }
    public Ranking(int anio, int mes, List<Donante> donantes) {
        this.anio = anio;
        this.mes = mes;
        this.donantes = donantes;
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.id;
    }

    public int getAnio() {
        return this.anio;
    }

    public int getMes() {
        return this.mes;
    }

    public List<Donante> getDonantes() {
        return this.donantes;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    public void setDonantes(List<Donante> donantes) {
        this.donantes = donantes;
    }
}
