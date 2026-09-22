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

    @PostMapping("/humanos")
    public ResponseEntity<PersonaHumanaDTO> crearHumano(@RequestBody PersonaHumanaDTO donante) {
        // TODO gestorDonantes.registrarDonante(donante);
        gestorDonantes.registrarDonanteSinNotificar(donante);
        return ResponseEntity.status(201).body(donante);
    }

    @PostMapping("/juridicos")
    public ResponseEntity<PersonaJuridicaDTO> crearJuridico(@RequestBody PersonaJuridicaDTO donante) {
        // TODO gestorDonantes.registrarDonante(pj);
        gestorDonantes.registrarDonanteSinNotificar(donante);
        return ResponseEntity.status(201).body(donante);
    }

    @PutMapping("/humanos/{mail}")
    public ResponseEntity<PersonaHumanaDTO> modificarHumano(@PathVariable String mail, @RequestBody PersonaHumanaDTO cambios) {
        return ResponseEntity.status(201).body(gestorDonantes.actualizarPersonaHumana(mail, cambios));
    }

    @PutMapping("/juridicos/{mail}")
    public ResponseEntity<PersonaJuridicaDTO> modificarJuridico(@PathVariable String mail, @RequestBody PersonaJuridicaDTO cambios) {
        return ResponseEntity.status(201).body(gestorDonantes.actualizarPersonaJuridica(mail, cambios));
    }

    @DeleteMapping("/{mail}")
    public ResponseEntity<DonanteDTO> deleteDonante(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorDonantes.eliminarDonante(mail));
    }

    @GetMapping("/{mail}/independientesPorMail")
    public ResponseEntity<ArrayList<DonacionIndependienteDTO>> getDonacionIndependientes(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorDonantes.getDonacionesIndependientesPorMail(mail));
    }

    @GetMapping("/{mail}/contactos")
    public ResponseEntity<ArrayList<Contacto>> getContactos(@PathVariable String mail) {
        return ResponseEntity.status(200).body(gestorDonantes.getContactosPorDonante(mail));
    }

    @PostMapping("/{mail}/contactos")
    public ResponseEntity<ArrayList<Contacto>> postContactos(@PathVariable String mail, @RequestBody Contacto contacto) {
        return ResponseEntity.status(200).body(gestorDonantes.agregarContactoADonante(mail, contacto));
    }
}
