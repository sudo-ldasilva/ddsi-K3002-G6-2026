package com.ddsi.donaciones.controller;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadExtraordinaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadRecurrente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.Representante.RepresentanteEntidadBeneficiaria;
import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;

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

    @GetMapping
    public ResponseEntity<ArrayList<EntidadBeneficiariaDTO>> getEntidades(){
        ArrayList<EntidadBeneficiaria> entidades = GestorEntidadesBeneficiarias.getInstance().getEntidadesBeneficiarias();
        ArrayList<EntidadBeneficiariaDTO> entidadesDTO =  new ArrayList<>();
        for(EntidadBeneficiaria entidad : entidades){
            entidadesDTO.add(entidad.toDto());
        }
        return ResponseEntity.status(200).body(entidadesDTO);
    }

    @PostMapping
    public ResponseEntity<EntidadBeneficiariaDTO> agregarEntidadBeneficiaria(@RequestBody EntidadBeneficiariaDTO entidad) {
        try {
            GestorEntidadesBeneficiarias.getInstance().agregarEntidadBeneficiaria(entidad);
            return ResponseEntity.status(201).body(entidad);
        } catch (Exception e) {
            return ResponseEntity.status(400).body(null);
        }
    }

    @GetMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> getEntidadBeneficiaria(@PathVariable String telefono){
        EntidadBeneficiaria entidadRegistrada = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        if (entidadRegistrada == null) return ResponseEntity.status(404).body(null);

        return ResponseEntity.status(200).body(entidadRegistrada.toDto());
    }

    @PutMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> actualizarEntidadBeneficiaria(@PathVariable String telefono, @RequestBody EntidadBeneficiariaDTO entidadCambiada){
        EntidadBeneficiaria entidadRegistrada = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);

        try{
            if (entidadRegistrada == null) return ResponseEntity.status(404).body(null);

            entidadRegistrada.setRazonSocial(entidadCambiada.getRazonSocial());
            entidadRegistrada.setTipo(entidadCambiada.getTipo());
            entidadRegistrada.setDireccion(entidadCambiada.getDireccion());
            entidadRegistrada.setRepresentantes(entidadCambiada.getRepresentantes().stream().map(r -> {
                try{
                    return new RepresentanteEntidadBeneficiaria(r.getContacto(), entidadRegistrada);
                } catch (Exception e){
                    throw new RuntimeException();
                }
            }).collect(Collectors.toCollection(ArrayList::new)));

            return ResponseEntity.status(201).body(entidadRegistrada.toDto());
        }catch (Exception e){
            return ResponseEntity.status(400).body(null);
        }



    }

    @DeleteMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> eliminarEntidadBeneficiaria(@PathVariable String telefono){
        EntidadBeneficiaria eliminada = GestorEntidadesBeneficiarias.getInstance().eliminarEntidad(telefono);
        if(eliminada == null){
            return ResponseEntity.status(404).body(null);
        }
        return ResponseEntity.status(200).body(eliminada.toDto());
    }

    @GetMapping("/{telefono}/necesidades")
    public ResponseEntity<ArrayList<CampaniaNecesidadDTO>> getNecesidades(@PathVariable String telefono){
        ArrayList<CampaniaNecesidad> necesidades = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono).getNecesidades();
        ArrayList<CampaniaNecesidadDTO> necesidadesDTO =  new ArrayList<>();
        for (CampaniaNecesidad nec : necesidades){
            necesidadesDTO.add(nec.toDTO());
        }
        return ResponseEntity.status(200).body(necesidadesDTO);
    }

    @PostMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> subirCampaniaNecesidad(@PathVariable String telefono, @RequestBody CampaniaNecesidadRecurrenteDTO cnr){
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        if (eb == null) return ResponseEntity.status(404).body(null);
        try {
            CampaniaNecesidadRecurrente cnrPosta = new CampaniaNecesidadRecurrente(cnr, eb);
            eb.agregarCampañaRecurrente(cnrPosta);
            return ResponseEntity.status(201).body(cnrPosta.toDto());
        } catch (Exception e) {
            return ResponseEntity.status(400).body(null);
        }
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<ArrayList<CampaniaNecesidadRecurrenteDTO>> getCampaniaNecesidad(@PathVariable String telefono){
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        if (eb == null) return ResponseEntity.status(404).body(null);
        ArrayList<CampaniaNecesidadRecurrenteDTO> campañas = eb.getCampañasRecurrentes()
                                                               .stream()
                                                               .map(cr -> cr.toDto())
                                                               .collect(Collectors.toCollection(ArrayList::new));
        return ResponseEntity.status(201).body(campañas);
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes/{uuid}")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> getCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid){
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        if (eb == null) return ResponseEntity.status(404).body(null);
        CampaniaNecesidadRecurrente cnr = eb.getCampañaRecurrente(uuid);
        if (cnr == null) return ResponseEntity.status(404).body(null);
        return ResponseEntity.status(200).body(cnr.toDto());
    }

    @PostMapping("/{telefono}/necesidadesExtraordinarias")
    public ResponseEntity<CampaniaNecesidadDTO> crearCampaniaNecesidadExtraordinaria(@PathVariable String telefono, @RequestBody CampaniaNecesidadDTO campania){
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        if (eb == null) return ResponseEntity.status(404).body(null);

        try {
            CampaniaNecesidadExtraordinaria campañaExtraordinaria = new CampaniaNecesidadExtraordinaria(campania, eb);
            eb.crearCampaniaNecesidad(campañaExtraordinaria);
            return ResponseEntity.status(201).body(campañaExtraordinaria.toDTO());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(400).body(null);
        }
    }

    @GetMapping("/{telefono}/necesidades/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> modificarCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid){
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        if (eb == null) return ResponseEntity.status(404).body(null);

        CampaniaNecesidad cn = eb.obtenerCampaniaNecesidad(uuid);
        return ResponseEntity.status((cn == null) ? 404 : 200).body((cn == null) ? null : cn.toDTO());
    }

    @DeleteMapping("/{telefono}/necesidades/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> eliminarCampania(@PathVariable String telefono, @PathVariable UUID uuid){
        CampaniaNecesidad eliminada = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono).eliminarCampaniaNecesidad(uuid);
        return ResponseEntity.status((eliminada != null) ? 200 : 404).body((eliminada == null) ? null : eliminada.toDTO());
    }
}
