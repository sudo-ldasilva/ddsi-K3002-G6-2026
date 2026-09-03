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
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaYaExisteException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.errors.SubcategoriaNotFoundException;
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
    public ResponseEntity<EntidadBeneficiariaDTO> agregarEntidadBeneficiaria(@RequestBody EntidadBeneficiariaDTO entidad) throws EntidadBeneficiariaYaExisteException {
        GestorEntidadesBeneficiarias.getInstance().agregarEntidadBeneficiaria(entidad);
        return ResponseEntity.status(201).body(entidad);
    }

    @GetMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> getEntidadBeneficiaria(@PathVariable String telefono) throws EntidadBeneficiariaNotFoundException{
        EntidadBeneficiaria entidadRegistrada = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        return ResponseEntity.status(200).body(entidadRegistrada.toDto());
    }

    @PutMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> actualizarEntidadBeneficiaria(@PathVariable String telefono, @RequestBody EntidadBeneficiariaDTO entidadCambiada) throws EntidadBeneficiariaNotFoundException{
        EntidadBeneficiaria entidadRegistrada = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);

        if (entidadRegistrada == null) return ResponseEntity.status(404).body(null);

        entidadRegistrada.setRazonSocial(entidadCambiada.getRazonSocial());
        entidadRegistrada.setTipo(entidadCambiada.getTipo());
        entidadRegistrada.setDireccion(entidadCambiada.getDireccion());
        entidadRegistrada.setRepresentantes(entidadCambiada.getRepresentantes().stream().map(r -> new RepresentanteEntidadBeneficiaria(r.getContacto(), entidadRegistrada)).collect(Collectors.toCollection(ArrayList::new)));

        return ResponseEntity.status(201).body(entidadRegistrada.toDto());
    }

    @DeleteMapping("/{telefono}")
    public ResponseEntity<EntidadBeneficiariaDTO> eliminarEntidadBeneficiaria(@PathVariable String telefono) throws EntidadBeneficiariaNotFoundException{
        EntidadBeneficiaria eliminada = GestorEntidadesBeneficiarias.getInstance().eliminarEntidad(telefono);
        return ResponseEntity.status(200).body(eliminada.toDto());
    }

    @GetMapping("/{telefono}/necesidades")
    public ResponseEntity<ArrayList<CampaniaNecesidadDTO>> getNecesidades(@PathVariable String telefono) throws EntidadBeneficiariaNotFoundException{
        ArrayList<CampaniaNecesidad> necesidades = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono).getNecesidades();
        ArrayList<CampaniaNecesidadDTO> necesidadesDTO =  new ArrayList<>();
        for (CampaniaNecesidad nec : necesidades){
            necesidadesDTO.add(nec.toDTO());
        }
        return ResponseEntity.status(200).body(necesidadesDTO);
    }

    @PostMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> subirCampaniaNecesidad(@PathVariable String telefono, @RequestBody CampaniaNecesidadRecurrenteDTO cnr) throws EntidadBeneficiariaNotFoundException, SubcategoriaNotFoundException, RuntimeException{
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        CampaniaNecesidadRecurrente cnrPosta = new CampaniaNecesidadRecurrente(cnr, eb);
        eb.agregarCampañaRecurrente(cnrPosta);
        return ResponseEntity.status(201).body(cnrPosta.toDto());
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes")
    public ResponseEntity<ArrayList<CampaniaNecesidadRecurrenteDTO>> getCampaniaNecesidad(@PathVariable String telefono) throws EntidadBeneficiariaNotFoundException{
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        ArrayList<CampaniaNecesidadRecurrenteDTO> campañas = eb.getCampañasRecurrentes()
                                                               .stream()
                                                               .map(cr -> cr.toDto())
                                                               .collect(Collectors.toCollection(ArrayList::new));
        return ResponseEntity.status(201).body(campañas);
    }

    @GetMapping("/{telefono}/necesidadesRecurrentes/{uuid}")
    public ResponseEntity<CampaniaNecesidadRecurrenteDTO> getCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid) throws EntidadBeneficiariaNotFoundException, NecesidadNotFoundException{
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        CampaniaNecesidadRecurrente cnr = eb.getCampañaRecurrente(uuid);
        return ResponseEntity.status(200).body(cnr.toDto());
    }

    @PostMapping("/{telefono}/necesidadesExtraordinarias")
    public ResponseEntity<CampaniaNecesidadDTO> crearCampaniaNecesidadExtraordinaria(@PathVariable String telefono, @RequestBody CampaniaNecesidadDTO campania) throws EntidadBeneficiariaNotFoundException{
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);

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
    public ResponseEntity<CampaniaNecesidadDTO> modificarCampaniaNecesidad(@PathVariable String telefono, @PathVariable UUID uuid) throws EntidadBeneficiariaNotFoundException, NecesidadNotFoundException{
        EntidadBeneficiaria eb = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono);
        CampaniaNecesidad cn = eb.obtenerCampaniaNecesidad(uuid);
        return ResponseEntity.status(200).body(cn.toDTO());
    }

    @DeleteMapping("/{telefono}/necesidades/{uuid}")
    public ResponseEntity<CampaniaNecesidadDTO> eliminarCampania(@PathVariable String telefono, @PathVariable UUID uuid) throws NecesidadNotFoundException, EntidadBeneficiariaNotFoundException{
        CampaniaNecesidad eliminada = GestorEntidadesBeneficiarias.getInstance().getEntidad(telefono).eliminarCampaniaNecesidad(uuid);
        return ResponseEntity.status(200).body(eliminada.toDTO());
    }
}
