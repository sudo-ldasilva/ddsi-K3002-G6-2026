package com.ddsi.logistica.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.service.GestorRecorrido;
import com.ddsi.logistica.service.GestorRuta;

@RestController
@RequestMapping("/rutas")
public class RutasController {

    @Autowired
    private GestorRuta gestorRuta;

    @Autowired
    private GestorRecorrido gestorRecorrido;

    @PostMapping
    public ResponseEntity<ArrayList<RutaDTO>> generarRutas(@RequestBody List<DonacionIndependienteDTO> donacionesDTO) {
        return ResponseEntity.status(201).body(gestorRuta.crearRutas(donacionesDTO));
    }

    @GetMapping("/activas")
    public ResponseEntity<List<RutaDTO>> obtenerRutasActivas(
            @RequestParam(name = "donante", required = false) UUID donanteUuid,
            @RequestParam(name = "entidad", required = false) UUID entidadUuid)
    {
        if (donanteUuid != null && entidadUuid != null) return ResponseEntity.status(400).build();
        return ResponseEntity.ok(gestorRuta.getRutasActivas(donanteUuid, entidadUuid));
    }

    @GetMapping("/ruta_de_hoy")
    public ResponseEntity<List<RutaDTO>> obtenerRuta() {
        return ResponseEntity.ok(gestorRuta.getRutasDeHoy());
    }

    @GetMapping("/{uuid}/mapa")
    public ResponseEntity<String> getMapa(@PathVariable UUID uuid) {
        return ResponseEntity.status(200).body(gestorRuta.getMapa(uuid));
    }

    @PostMapping("/{uuid}/iniciar")
    public ResponseEntity<RutaDTO> cambiarEstadoEnTraslado(@PathVariable UUID uuid) {
        RutaDTO ruta = gestorRuta.registrarInicioDeRuta(uuid);
        return ResponseEntity.status(200).body(ruta);
    }

    /* proxima parada a la que tiene que ir el chofer */
    @GetMapping("/{uuid}/mapa/siguiente")
    public ResponseEntity<String> getMapaSiguienteTramo(@PathVariable UUID uuid) {
        String mapa = gestorRecorrido.getMapaSiguienteTramo(uuid);
        return mapa == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(mapa);
    }

    /*el chofer marca que llego a una parada, para marcarla como visitada y que le aparezca la siguiente en la ruta */
    @PostMapping("/{uuid}/paradas/{parada}/visitada")
    public ResponseEntity<RutaDTO> registrarParadaVisitada(@PathVariable UUID uuid, @PathVariable UUID parada) {
        return ResponseEntity.ok(gestorRecorrido.registrarVisitaParada(uuid, parada));
    }

    /*el chofer informa que no paso por la parada: sus entregas quedan como fallidas y sigue con la proxima*/
    @PostMapping("/{uuid}/paradas/{parada}/no_visitada")
    public ResponseEntity<RutaDTO> registrarParadaNoVisitada(@PathVariable UUID uuid, @PathVariable UUID parada) {
        return ResponseEntity.ok(gestorRecorrido.registrarParadaNoVisitada(uuid, parada));
    }

    /* cuando el chofer llegue al deposito marca si esta disponible o no el camion para la proxima entrega*/
    @PostMapping("/{uuid}/camion/disponibilidad")
    public ResponseEntity<RutaDTO> informarDisponibilidadCamion(@PathVariable UUID uuid,
                                                                @RequestParam(defaultValue = "true") boolean disponible) {
        return ResponseEntity.ok(gestorRecorrido.informarDisponibilidadCamion(uuid, disponible));
    }
}