package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.dto.BienRequestDTO;
import com.ddsi.donaciones.dto.BienResponseDTO;
import com.ddsi.donaciones.errors.BienNotFoundException;
import com.ddsi.donaciones.errors.BienYaExistenteException;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.BienRepository;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestorBienes {
    private final BienRepository bienRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final Mapper mapper;

    @Autowired
    public GestorBienes(BienRepository bienRepository, SubcategoriaRepository subcategoriaRepository, Mapper mapper) {
        this.bienRepository = bienRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.mapper = mapper;
    }

    public Bien getBien(Long id) {
        return bienRepository.findById(id).orElseThrow(BienNotFoundException::new);
    }

    public BienResponseDTO getBienDTO(Long id) {
        return mapper.toDTO(this.getBien(id));
    }

    public List<BienResponseDTO> getBienesEnDepositoDTO() {
        return bienRepository.findEnDeposito()
                             .stream()
                             .map(mapper::toDTO)
                             .toList();
    }

    public List<BienResponseDTO> getBienesDTO() {
        return bienRepository.findByActivo(true).stream().map(mapper::toDTO).toList();
    }

    public List<BienResponseDTO> getBienesSubcategoria(Long subcategoria) {
        return bienRepository.findByActivoAndSubcategoria_Id(true, subcategoria).stream().map(mapper::toDTO).toList();
    }

    public BienResponseDTO agregarBien(BienRequestDTO bienDTO) {
        if (bienRepository.existsByDescripcionAndActivoTrue(bienDTO.getDescripcion())) throw new BienYaExistenteException();

        Bien bien = new Bien(
            bienDTO.getDescripcion(),
            bienDTO.getFoto(),
            subcategoriaRepository.findById(bienDTO.getSubcategoria()).orElseThrow(SubcategoriaNotFoundException::new),
            bienDTO.getPeso(),
            bienDTO.getVolumen(),
            true
        );
        return mapper.toDTO(bienRepository.save(bien));
    }

    public BienResponseDTO modificarBien(Long id, BienRequestDTO bienDTO) {
        Bien guardado = this.getBien(id);
        if (!guardado.getActivo()) throw new BienNotFoundException();
        guardado.setDescripcion(bienDTO.getDescripcion());
        guardado.setFoto(bienDTO.getFoto());
        //No se puede modificar la subcategoria xq puede llevar a errores con las donaciones y necesidades
        guardado.setPeso(bienDTO.getPeso());
        guardado.setVolumen(bienDTO.getVolumen());
        return mapper.toDTO(bienRepository.save(guardado));
    }

    public BienResponseDTO eliminarBien(Long id) {
        Bien guardado = this.getBien(id);
        if (!guardado.getActivo()) throw new BienNotFoundException();
        guardado.setActivo(false);
        return mapper.toDTO(bienRepository.save(guardado));
    }

}
