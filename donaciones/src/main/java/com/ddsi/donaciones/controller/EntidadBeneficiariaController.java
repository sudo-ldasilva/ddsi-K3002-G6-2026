package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadExtraordinaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadRecurrente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/entidadesBeneficiarias")
public class EntidadBeneficiariaController{

    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;
    private final Mapper mapper;

    public EntidadBeneficiariaController(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias, Mapper mapper) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ArrayList<EntidadBeneficiariaDTO>> getEntidades(){
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.getEntidadesBeneficiarias());
    }

    @PostMapping
    public ResponseEntity<EntidadBeneficiariaDTO> agregarEntidadBeneficiaria(@RequestBody EntidadBeneficiariaDTO entidad) {
        gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(entidad);
        return ResponseEntity.status(201).body(entidad);
    }

    @GetMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> getEntidadBeneficiaria(@PathVariable String telefono) {
        EntidadBeneficiariaDTO entidadRegistrada = gestorEntidadesBeneficiarias.getEntidad(telefono);
        return ResponseEntity.status(200).body(entidadRegistrada);
    }

    @PutMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> actualizarEntidadBeneficiaria(@PathVariable String telefono, @RequestBody EntidadBeneficiariaDTO entidadCambiada) {
        EntidadBeneficiaria entidadRegistrada = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono));

        entidadRegistrada.setRazonSocial(entidadCambiada.getRazonSocial());
        entidadRegistrada.setTipo(entidadCambiada.getTipo());
        entidadRegistrada.setDireccion(entidadCambiada.getDireccion());
        entidadRegistrada.setRepresentantes(entidadCambiada.getRepresentantes());

        return ResponseEntity.status(201).body(mapper.toDTO(entidadRegistrada));
    }

    @DeleteMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> eliminarEntidadBeneficiaria(@PathVariable String telefono) {
        return ResponseEntity.status(200).body(gestorEntidadesBeneficiarias.eliminarEntidad(telefono));
    }

    @GetMapping("/{telefono}/necesidades")
    public ResponseEntity<ArrayList<CampaniaNecesidadDTO>> getNecesidades(@PathVariable String telefono) {
        ArrayList<CampaniaNecesidad> necesidades = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono)).getNecesidades();
        return ResponseEntity.status(200).body(necesidades.stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new)));
    }

    @PostMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> subirCampaniaNecesidad(@PathVariable String telefono, @RequestBody CampaniaNecesidadRecurrenteDTO cnr) {
        EntidadBeneficiaria eb = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono));
        eb.agregarCampañaRecurrente(mapper.toEntity(cnr));
        return ResponseEntity.status(201).body(cnr);
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<ArrayList<CampaniaNecesidadRecurrenteDTO>> getCampaniaNecesidad(@PathVariable String telefono) {
        EntidadBeneficiaria eb = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono));
        ArrayList<CampaniaNecesidadRecurrenteDTO> campañas = eb.getCampañasRecurrentes()
                                                               .stream()
                                                               .map(mapper::toDTO)
                                                               .collect(Collectors.toCollection(ArrayList::new));
        return ResponseEntity.status(201).body(campañas);
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes/{uuid}")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> getCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid) {
        EntidadBeneficiaria eb = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono));
        CampaniaNecesidadRecurrente cnr = eb.getCampañaRecurrente(uuid);
        return ResponseEntity.status(200).body(mapper.toDTO(cnr));
    }

    @PostMapping("/{telefono}/necesidadesExtraordinarias")
    public ResponseEntity<CampaniaNecesidadDTO> crearCampaniaNecesidadExtraordinaria(@PathVariable String telefono, @RequestBody CampaniaNecesidadDTO campania) {
        EntidadBeneficiaria eb = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono));

        try {
            CampaniaNecesidadExtraordinaria campañaExtraordinaria = mapper.toCampaniaNecesidadExtraordinaria(campania);
            eb.crearCampaniaNecesidad(campañaExtraordinaria);
            return ResponseEntity.status(201).body(mapper.toDTO(campañaExtraordinaria));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(400).body(null);
        }
    }

    @GetMapping("/{telefono}/necesidades/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> modificarCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid) {
        EntidadBeneficiaria eb = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono));
        CampaniaNecesidad cn = eb.obtenerCampaniaNecesidad(uuid);
        return ResponseEntity.status(200).body(mapper.toDTO(cn));
    }

    @DeleteMapping("/{telefono}/necesidades/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> eliminarCampania(@PathVariable String telefono, @PathVariable UUID uuid) {
        CampaniaNecesidad eliminada = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(telefono)).eliminarCampaniaNecesidad(uuid);
        return ResponseEntity.status(200).body(mapper.toDTO(eliminada));
    }
}
