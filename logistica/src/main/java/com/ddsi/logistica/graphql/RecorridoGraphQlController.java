package com.ddsi.logistica.graphql;

import java.util.UUID;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.service.GestorRecorrido;

/** Operaciones GraphQL del seguimiento del recorrido (equivalentes a las de /rutas/{uuid}/...). */
@Controller
public class RecorridoGraphQlController {

    private final GestorRecorrido gestorRecorrido;

    public RecorridoGraphQlController(GestorRecorrido gestorRecorrido) {
        this.gestorRecorrido = gestorRecorrido;
    }

    @QueryMapping
    public String mapaSiguienteTramo(@Argument UUID uuid) {
        return gestorRecorrido.getMapaSiguienteTramo(uuid);
    }

    @MutationMapping
    public RutaDTO registrarParadaVisitada(@Argument UUID ruta, @Argument UUID parada) {
        return gestorRecorrido.registrarVisitaParada(ruta, parada);
    }

    @MutationMapping
    public RutaDTO informarDisponibilidadCamion(@Argument UUID ruta, @Argument boolean disponible) {
        return gestorRecorrido.informarDisponibilidadCamion(ruta, disponible);
    }
}
