package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.NecesidadIndividualDTO;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class CampaniaNecesidadExtraordinaria extends CampaniaNecesidad {
    private String situacionExcepcional;

    public CampaniaNecesidadExtraordinaria(CampaniaNecesidadDTO campaniaDto, EntidadBeneficiaria eb) {
        this(
            eb,
            campaniaDto.getDescripcion(),
            null,
            campaniaDto.getSituacionExcepcional(),
            campaniaDto.getFechaInicio()
        );


        this.necesidades = new ArrayList<>();
        for (NecesidadIndividualDTO n : campaniaDto.getNecesidades()) {
            this.necesidades.add(new NecesidadIndividual(n, this));
        }
    }

    public CampaniaNecesidadExtraordinaria(EntidadBeneficiaria entidadBeneficiaria, String descripcion, ArrayList<NecesidadIndividual> necesidades, String situacionExcepcional, LocalDate fechaInicio) {
        if(situacionExcepcional==null) throw new RuntimeException();
        super(entidadBeneficiaria, descripcion, necesidades, fechaInicio);
        this.situacionExcepcional = situacionExcepcional;
    }

    public String getSituacionExcepcional() {
        return situacionExcepcional;
    }

    public void setSituacionExcepcional(String situacionExcepcional) {
        this.situacionExcepcional = situacionExcepcional;
    }

    @Override
    public CampaniaNecesidadDTO toDTO() {
        return new CampaniaNecesidadDTO(getUuid(),"Extraordinaria",necesidades.stream().map( n -> n.toDTO() ).collect(Collectors.toCollection(ArrayList::new)),descripcion,null,situacionExcepcional);
    }
}
