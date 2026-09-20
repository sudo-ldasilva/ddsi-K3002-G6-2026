package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonanteDTO;
import com.ddsi.donaciones.dto.PersonaJuridicaDTO;
import com.ddsi.donaciones.dto.PersonaHumanaDTO;
import com.ddsi.donaciones.errors.DonanteNoEsPersonaHumanaException;
import com.ddsi.donaciones.errors.DonanteNoEsPersonaJuridicaException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorDonantes;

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
@RequestMapping("/donantes")
public class DonanteController {

    private final GestorDonantes gestorDonantes;
    private final GestorDonaciones gestorDonaciones;
    private final Mapper mapper;

    public DonanteController(GestorDonantes gestorDonantes, GestorDonaciones gestorDonaciones, Mapper mapper) {
        this.gestorDonantes = gestorDonantes;
        this.gestorDonaciones = gestorDonaciones;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ArrayList<DonanteDTO>> getDonantes() {
        return ResponseEntity.status(200).body(gestorDonantes.getDonantes());
    }

    @GetMapping("/{mail}/independientesPorMail")
    public ResponseEntity<ArrayList<DonacionIndependienteDTO>> getDonacionIndependientes(@PathVariable String mail) {
        ArrayList<DonacionIndependienteDTO> donaciones = gestorDonaciones //TODO sacar cuando se delegue al service
                .getDonacionesIndependientes()
                .stream()
                .filter(d -> d.getMailDonante().equalsIgnoreCase(mail))
                .collect(Collectors.toCollection(ArrayList::new));
        return ResponseEntity.status(200).body(donaciones);
    }

    @GetMapping("/{mail}/contactos")
    public ResponseEntity<ArrayList<Contacto>> getContactos(@PathVariable String mail) {
        DonanteDTO donante = gestorDonantes.getDonante(mail);
        return ResponseEntity.status(200).body(donante.getMediosDeContacto());
    }

    @PostMapping("/{mail}/contactos")
    public ResponseEntity<ArrayList<Contacto>> postContactos(@PathVariable String mail, @RequestBody Contacto contacto) {
        Donante donante = mapper.toEntity(gestorDonantes.getDonante(mail));
        donante.agregarContacto(contacto);
        return ResponseEntity.status(200).body(donante.getMediosDeContacto());
    }

    @PostMapping("/humanos")
    public ResponseEntity<PersonaHumana> crearHumano(@RequestBody PersonaHumana donante) {
        // TODO gestorDonantes.registrarDonante(donante);
        gestorDonantes.registrarDonanteSinNotificar(donante);
        return ResponseEntity.status(201).body(donante);
    }

    @PostMapping("/juridicos")
    public ResponseEntity<PersonaJuridicaDTO> crearJuridico(@RequestBody PersonaJuridicaDTO donante) {
        try{
            PersonaJuridica pj = mapper.toEntity(donante);

            // TODO gestorDonantes.registrarDonante(pj);
            gestorDonantes.registrarDonanteSinNotificar(pj);
            return ResponseEntity.status(201).body(mapper.toDTO(pj));
        } catch (Exception e){
            return ResponseEntity.status(400).body(null);
        }
    }

    @PutMapping("/humanos/{mail}")
    public ResponseEntity<PersonaHumanaDTO> modificarHumano(@PathVariable String mail, @RequestBody PersonaHumana cambios) {
        Donante donante = mapper.toEntity(gestorDonantes.getDonante(mail));

        if ( !(donante instanceof PersonaHumana) ) {
            throw new DonanteNoEsPersonaHumanaException();
        }

        PersonaHumana humana = (PersonaHumana) donante;
        humana.setNombreYApellido(cambios.getNombreYApellido());
        humana.setEdad(cambios.getEdad());
        humana.setGenero(cambios.getGenero());
        humana.setDireccion(cambios.getDireccion());
        try {
            humana.setMedioPredeterminado(cambios.getMedioPredeterminado());
        } catch (Exception e) {
            throw new Error("Medio predeterminado no está incluido dentro de los medios de contacto");
        }

        return ResponseEntity.status(201).body(mapper.toDTO(humana));
    }

    @PutMapping("/juridicos/{mail}")
    public ResponseEntity<PersonaJuridicaDTO> modificarJuridico(@PathVariable String mail, @RequestBody PersonaJuridicaDTO cambios) {
        Donante donante = mapper.toEntity(gestorDonantes.getDonante(mail));

        if ( !(donante instanceof PersonaJuridica) ) throw new DonanteNoEsPersonaJuridicaException();

        PersonaJuridica juridica = (PersonaJuridica) donante;

        juridica.setMediosDeContacto(cambios.getMediosDeContacto());
        juridica.setDocumento(cambios.getDocumento());
        juridica.setRazonSocial(cambios.getRazonSocial());
        juridica.setTipo(cambios.getTipoPersonaJuridica());
        juridica.setRubro(cambios.getRubro());
        juridica.setRepresentantes(cambios.getRepresentantes());

        return ResponseEntity.status(201).body(mapper.toDTO(juridica));
    }

    @DeleteMapping("/{mail}")
    public ResponseEntity<DonanteDTO> deleteDonante(@PathVariable String mail) {
        DonanteDTO eliminado = gestorDonantes.eliminarDonante(mail);
        return ResponseEntity.status(200).body(eliminado);
    }
}
