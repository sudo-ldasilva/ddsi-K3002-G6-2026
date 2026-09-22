package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.UUID;

@Repository
public class CampaniaNecesidadRepository {
    private ArrayList<CampaniaNecesidad> campaniasNecesidad;

    public CampaniaNecesidadRepository(ArrayList<CampaniaNecesidad> campaniasNecesidad) {
        this.campaniasNecesidad = campaniasNecesidad;
    }

    public CampaniaNecesidad getCampaniaNecesidad(UUID uuid) {
        return campaniasNecesidad.stream().filter(c -> c.getUuid().equals(uuid)).findFirst().orElse(null);
    }

    public void guardarCampaniaNecesidad(CampaniaNecesidad cn) {
        CampaniaNecesidad guardada = this.getCampaniaNecesidad(cn.getUuid());
        if(guardada == null) {
            this.campaniasNecesidad.add(cn);
        }
    }

    public CampaniaNecesidad eliminarCampaniaNecesidad(UUID uuid) {
        CampaniaNecesidad eliminada = this.getCampaniaNecesidad(uuid);
        return campaniasNecesidad.remove(eliminada)? eliminada : null;
    }
}
