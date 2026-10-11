package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.dto.DireccionDTO;
import com.ddsi.donaciones.errors.CiudadNotFoundException;
import com.ddsi.donaciones.errors.DireccionNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CiudadRepository;
import com.ddsi.donaciones.repository.DireccionRepository;
import com.ddsi.donaciones.repository.PaisRepository;
import com.ddsi.donaciones.repository.ProvinciaRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GestorDirecciones {
    private final PaisRepository paisRepository;
    private final ProvinciaRepository provinciaRepository;
    private final CiudadRepository ciudadRepository;
    private final DireccionRepository direccionRepository;
    private final Mapper mapper;

    @Autowired
    public GestorDirecciones(PaisRepository paisRepository, ProvinciaRepository provinciaRepository, CiudadRepository ciudadRepository, DireccionRepository direccionRepository, Mapper mapper) {
        this.paisRepository = paisRepository;
        this.provinciaRepository = provinciaRepository;
        this.ciudadRepository = ciudadRepository;
        this.direccionRepository = direccionRepository;
        this.mapper = mapper;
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

    public DireccionDTO registrarDireccion(DireccionDTO direccionDTO) {
        Optional<Direccion> existente = direccionRepository.findByCallePrincipalAndAlturaAndNroDepartamentoAndCiudad(
            direccionDTO.getCallePrincipal(),
            direccionDTO.getAltura(),
            direccionDTO.getNroDepartamento(),
            ciudadRepository.findById(direccionDTO.getCiudad_id()).orElseThrow(() -> new CiudadNotFoundException())
        );

        if (!existente.isEmpty()) return mapper.toDTO(existente.get());

        Direccion direccion = new Direccion(direccionDTO.getCallePrincipal(), direccionDTO.getCalleEntre1(), direccionDTO.getCalleEntre2(), direccionDTO.getAltura(), direccionDTO.getNroDepartamento(),
                ciudadRepository.findById(direccionDTO.getCiudad_id()).orElseThrow(CiudadNotFoundException::new));
        direccionRepository.save(direccion);

        return mapper.toDTO(direccion);
    }

    public DireccionDTO obtenerDireccion(UUID direccionUUID) {
        return mapper.toDTO(direccionRepository.findById(direccionUUID).orElseThrow( () -> new DireccionNotFoundException() ));
    }

    public Ciudad obtenerCiudad(Long ciudad) {
        return ciudadRepository.findById(ciudad).orElseThrow(() -> new CiudadNotFoundException());
    }

}
