package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.repository.CiudadRepository;
import com.ddsi.donaciones.repository.PaisRepository;
import com.ddsi.donaciones.repository.ProvinciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestorDirecciones {
    private final PaisRepository paisRepository;
    private final ProvinciaRepository provinciaRepository;
    private final CiudadRepository ciudadRepository;

    @Autowired
    public GestorDirecciones(PaisRepository paisRepository, ProvinciaRepository provinciaRepository, CiudadRepository ciudadRepository) {
        this.paisRepository = paisRepository;
        this.provinciaRepository = provinciaRepository;
        this.ciudadRepository = ciudadRepository;
    }

    public List<Pais> getPaises() {
        return paisRepository.findAll();
    }

    public List<Provincia> getProvinciasDePais(Integer id) {
        return provinciaRepository.findByPais_Id(id);
    }

    public List<Ciudad> getCiudadesDeProvincia(Long id) {
        return ciudadRepository.findByProvincia_Id(id);
    }

}
