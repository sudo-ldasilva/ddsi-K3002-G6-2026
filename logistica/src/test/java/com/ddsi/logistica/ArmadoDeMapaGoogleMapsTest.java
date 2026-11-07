package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.ddsi.logistica.domain.Rutas.ArmadoDeMapaGoogleMaps;

/** Tests unitarios del armado del link de Google Maps. */
class ArmadoDeMapaGoogleMapsTest {

    private final ArmadoDeMapaGoogleMaps armado = new ArmadoDeMapaGoogleMaps();

    @Test
    void generarLinkMapa_unePorBarrasYReemplazaLosEspaciosPorMas() {
        String link = armado.generarLinkMapa(new ArrayList<>(List.of("Av. Medrano 951", "Calle Falsa 123")));

        assertEquals("https://www.google.com/maps/dir/Av.+Medrano+951/Calle+Falsa+123", link);
    }

    @Test
    void generarLinkMapa_conUnaSolaDireccion_noAgregaBarraFinal() {
        String link = armado.generarLinkMapa(new ArrayList<>(List.of("Av. Medrano 951")));

        assertEquals("https://www.google.com/maps/dir/Av.+Medrano+951", link);
    }

    @Test
    void generarLinkMapa_sinDirecciones_devuelveSoloLaBase() {
        assertEquals("https://www.google.com/maps/dir/", armado.generarLinkMapa(new ArrayList<>()));
    }
}
