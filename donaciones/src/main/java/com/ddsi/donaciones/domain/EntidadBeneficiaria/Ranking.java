package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class Ranking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length=30, nullable=false)
    @NotBlank
    private String algoritmo;

    @ManyToMany
    private List<CampaniaNecesidad> campanias = new ArrayList<>();


    public Ranking() {
    }

    public Ranking(String algoritmo, List<CampaniaNecesidad> campanias) {
        if (algoritmo==null || campanias==null) throw new UnprocessableEntityException();
        this.algoritmo = algoritmo;
        this.campanias = campanias;
    }


    public Long getId() {
        return id;
    }

    public String getAlgoritmo() {return algoritmo;}

    public List<CampaniaNecesidad> getCampanias() {return campanias;}


    public void setId(Long id) {
        this.id = id;
    }

    public void setAlgoritmo(String algoritmo) {
        this.algoritmo = algoritmo;
    }

    public void setCampanias(List<CampaniaNecesidad> campanias) {
        this.campanias = campanias;
    }

}
