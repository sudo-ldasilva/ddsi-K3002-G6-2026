package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;

public class Rankeador {
    private ArrayList<AlgoritmoSeleccion> algoritmos;

    public Rankeador(ArrayList<AlgoritmoSeleccion> algoritmos) {
        this.algoritmos = algoritmos;
    }

    public ArrayList<Ranking> generarRankings(DonacionIndependiente donacionIndependiente) throws Exception {
        //comparo los rankings
        //TODO Definir si usamos o no try/catch
        ArrayList<Ranking> rankings = algoritmos.stream()
                                                .map(a -> {
                                                    try{
                                                        return a.generarRanking(donacionIndependiente);
                                                    } catch(Exception e){
                                                        throw new RuntimeException(e);
                                                    }
                                                })
                                                .collect(Collectors.toCollection(ArrayList::new));
        // System.out.println("----");
        // for (Ranking r : rankings) {
        //     System.out.println("Ranking method: " + r.getAlgoritmo());
        //     for (CampaniaNecesidad campaña : r.getCampañas()) {
        //         System.out.println("camp: " + campaña.getEntidadBeneficiaria().getRazonSocial());
        //     }
        //     System.out.println("----");
        // }

        ArrayList<CampaniaNecesidad> campaniasCompartidas = new ArrayList<CampaniaNecesidad>(
            rankings.stream()
                    .map(r -> r.getCampañas())
                    .reduce(
                        rankings.getFirst().getCampañas(),
                        (x, y ) -> x.stream()
                                    .filter(y::contains)
                                    .collect(Collectors.toCollection(ArrayList::new))
                    )
        );

        // for (CampaniaNecesidad campaña : campaniasCompartidas) {
        //     System.out.println("camp: " + campaña.getEntidadBeneficiaria().getRazonSocial());
        // }
        // System.out.println("Entra al if: " + !campaniasCompartidas.isEmpty());
        if(!campaniasCompartidas.isEmpty()) {
            String algoritmo = "final";
            Ranking ranking = new Ranking(algoritmo, campaniasCompartidas);
            ArrayList<Ranking> rankingCompartido = new ArrayList<>();
            rankingCompartido.add(ranking);
            return rankingCompartido;
        }
        return rankings;
    }
}
