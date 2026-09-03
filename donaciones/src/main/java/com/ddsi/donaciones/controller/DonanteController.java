package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Representante.RepresentantePersonaJuridica;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonanteDTO;
import com.ddsi.donaciones.dto.PersonaJuridicaDTO;
import com.ddsi.donaciones.errors.DonanteNotFoundException;
import com.ddsi.donaciones.errors.DonanteNoEsPersonaHumanaException;
import com.ddsi.donaciones.errors.DonanteNoEsPersonaJuridicaException;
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

    @GetMapping
    public ResponseEntity<ArrayList<DonanteDTO>> getDonantes() {
        return ResponseEntity.status(200).body(GestorDonantes.getInstance().getDonantes().stream().map(d -> d.toDTO()).collect(Collectors.toCollection(ArrayList::new)));
    }

    @GetMapping("/{mail}/independientesPorMail")
    public ResponseEntity<ArrayList<DonacionIndependienteDTO>> getDonacionIndependientes(@PathVariable String mail) {
        ArrayList<DonacionIndependienteDTO> donaciones = GestorDonaciones.getInstance()
                .getDonacionesIndependientes()
                .stream()
                .filter(d -> d.getDonacion().getDonante().getMail().equalsIgnoreCase(mail))
                .map(d -> d.toDto())
                .collect(Collectors.toCollection(ArrayList::new));
        return ResponseEntity.status(200).body(donaciones);
    }

    @GetMapping("/{mail}/contactos")
    public ResponseEntity<ArrayList<Contacto>> getContactos(@PathVariable String mail) throws DonanteNotFoundException {
        Donante donante = GestorDonantes.getInstance().getDonante(mail);
        return ResponseEntity.status(200).body(donante.getMediosDeContacto());
    }

    @PostMapping("/{mail}/contactos")
    public ResponseEntity<ArrayList<Contacto>> postContactos(@PathVariable String mail, @RequestBody Contacto contacto) throws DonanteNotFoundException {
        Donante donante = GestorDonantes.getInstance().getDonante(mail);
        donante.agregarContacto(contacto);
        return ResponseEntity.status(200).body(donante.getMediosDeContacto());
    }

    @PostMapping("/humanos")
    public ResponseEntity<PersonaHumana> crearHumano(@RequestBody PersonaHumana donante) {
        // TODO GestorDonantes.getInstance().registrarDonante(donante);
        GestorDonantes.getInstance().registrarDonanteSinNotificar(donante);
        return ResponseEntity.status(201).body(donante);
    }

    @PostMapping("/juridicos")
    public ResponseEntity<PersonaJuridicaDTO> crearJuridico(@RequestBody PersonaJuridicaDTO donante) {
        try{
            PersonaJuridica pj = new PersonaJuridica(donante);

            // TODO GestorDonantes.getInstance().registrarDonante(pj);
            GestorDonantes.getInstance().registrarDonanteSinNotificar(pj);
            return ResponseEntity.status(201).body(pj.toDTO());
        } catch (Exception e){
            return ResponseEntity.status(400).body(null);
        }
    }

    @PutMapping("/humanos/{mail}")
    public ResponseEntity<PersonaHumana> modificarHumano(@PathVariable String mail, @RequestBody PersonaHumana cambios) throws DonanteNotFoundException, DonanteNoEsPersonaHumanaException {
        Donante donante = GestorDonantes.getInstance().getDonante(mail);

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

        return ResponseEntity.status(201).body(humana);
    }

    @PutMapping("/juridicos/{mail}")
    public ResponseEntity<PersonaJuridicaDTO> modificarJuridico(@PathVariable String mail, @RequestBody PersonaJuridicaDTO cambios) throws DonanteNotFoundException, DonanteNoEsPersonaJuridicaException {
        Donante donante = GestorDonantes.getInstance().getDonante(mail);

        if ( !(donante instanceof PersonaJuridica) ) throw new DonanteNoEsPersonaJuridicaException();

        PersonaJuridica juridica = (PersonaJuridica) donante;

        juridica.setMediosDeContacto(cambios.getMediosDeContacto());
        juridica.setDocumento(cambios.getDocumento());
        juridica.setRazonSocial(cambios.getRazonSocial());
        juridica.setTipo(cambios.getTipo());
        juridica.setRubro(cambios.getRubro());
        juridica.setRepresentantes(cambios.getRepresentantes().stream().map(r -> new RepresentantePersonaJuridica(r.getContacto(), juridica)).collect(Collectors.toCollection(ArrayList::new)));

        return ResponseEntity.status(201).body(juridica.toDTO());
    }

    @DeleteMapping("/{mail}")
    public ResponseEntity<DonanteDTO> deleteDonante(@PathVariable String mail) throws DonanteNotFoundException {
        Donante eliminado = GestorDonantes.getInstance().eliminarDonante(mail);
        return ResponseEntity.status(200).body(eliminado.toDTO());
    }
}
