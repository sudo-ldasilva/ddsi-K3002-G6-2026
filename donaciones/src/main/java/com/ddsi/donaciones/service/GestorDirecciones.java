package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.dto.DireccionRequestDTO;
import com.ddsi.donaciones.dto.DireccionResponseDTO;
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

    public Direccion registrarDireccion(DireccionRequestDTO dto) {
        if (dto.getCiudadId() == null) throw new CiudadNotFoundException();

        Optional<Direccion> existente = direccionRepository.findByCallePrincipalAndAlturaAndNroDepartamentoAndCiudad(
            dto.getCallePrincipal(),
            dto.getAltura(),
            dto.getNroDepartamento(),
            ciudadRepository.findById(dto.getCiudadId()).orElseThrow(CiudadNotFoundException::new)
        );

        if (existente.isPresent()) return existente.get();

        Direccion direccion = new Direccion(
            dto.getCallePrincipal(),
            dto.getCalleEntre1(),
            dto.getCalleEntre2(),
            dto.getAltura(),
            dto.getNroDepartamento(),
            ciudadRepository.findById(dto.getCiudadId()).orElseThrow(CiudadNotFoundException::new)
        );

        GeolocalizadorService geolocalizador = new GeolocalizadorService();
        geolocalizador.geolocalizarDireccion(direccion);

        return direccionRepository.save(direccion);
    }

    public DireccionResponseDTO obtenerDireccion(UUID direccionUUID) {
        return mapper.toDTO(direccionRepository.findById(direccionUUID).orElseThrow(DireccionNotFoundException::new));
    }

    public Ciudad obtenerCiudad(Long ciudad) {
        return ciudadRepository.findById(ciudad).orElseThrow(CiudadNotFoundException::new);
    }

}
