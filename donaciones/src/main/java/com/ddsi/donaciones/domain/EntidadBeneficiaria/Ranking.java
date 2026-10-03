package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import jakarta.persistence.*;

import java.util.ArrayList;

@Entity
@Table
public class Ranking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String algoritmo;

    @ManyToMany
    private ArrayList<CampaniaNecesidad> campañas;


    public Ranking() {
    }

    public Ranking(String algoritmo, ArrayList<CampaniaNecesidad> campañas) {
        if (algoritmo==null || campañas==null) throw new RuntimeException();
        this.algoritmo = algoritmo;
        this.campañas = campañas;
    }


    public Long getId() {
        return id;
    }

    public String getAlgoritmo() {return algoritmo;}

    public ArrayList<CampaniaNecesidad> getCampañas() {return campañas;}


    public void setId(Long id) {
        this.id = id;
    }

    public void setAlgoritmo(String algoritmo) {
        this.algoritmo = algoritmo;
    }

    public void setCampañas(ArrayList<CampaniaNecesidad> campañas) {
        this.campañas = campañas;
    }

}
