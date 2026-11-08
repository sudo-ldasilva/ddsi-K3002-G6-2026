package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Rutas.ArmadoDeMapa;

class ArmadoDeMapaGoogleMapsTest {

    private Direccion direccion(String calle) {
        return new Direccion(UUID.randomUUID(), calle, "CABA", "Argentina");
    }

    @Test
    void generarLinkMapa_unePorBarrasYReemplazaLosEspaciosPorMas() {
        ArrayList<Direccion> direcciones = new ArrayList<>(List.of(
            direccion("Av. Medrano 951"),
            direccion("Calle Falsa 123")
        ));

        String link = ArmadoDeMapa.generarLinkMapa(direcciones);

        assertEquals(
            "https://www.google.com/maps/dir/Av.+Medrano+951/Calle+Falsa+123",
            link
        );
    }

    @Test
    void generarLinkMapa_conUnaSolaDireccion_noAgregaBarraFinal() {
        ArrayList<Direccion> direcciones = new ArrayList<>(List.of(
            direccion("Av. Medrano 951")
        ));

        String link = ArmadoDeMapa.generarLinkMapa(direcciones);

        assertEquals(
            "https://www.google.com/maps/dir/Av.+Medrano+951",
            link
        );
    }

    @Test
    void generarLinkMapa_sinDirecciones_devuelveSoloLaBase() {
        assertEquals(
            "https://www.google.com/maps/dir/",
            ArmadoDeMapa.generarLinkMapa(new ArrayList<>())
        );
    }
}
