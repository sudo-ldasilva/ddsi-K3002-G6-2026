package com.ddsi.logistica;

import java.util.ArrayList;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.springframework.boot.test.context.SpringBootTest;

import com.ddsi.logistica.domain.*;
import com.ddsi.logistica.service.GestorRuta;

@SpringBootTest
class LogisticaApplicationTests {
    Direccion deposito = new Direccion(
        "Mercedes 1951",
        "CABA",
        "Argentina"
    );
    DonacionIndependiente donacion1 = new DonacionIndependiente(
        UUID.randomUUID(),
        125,
        50,
        "Hospital Garrahan",
        new Direccion(
            "Av. Medrano 951",
            "CABA",
            "Argentina"
            ),
        deposito
    );
    DonacionIndependiente donacion2 = new DonacionIndependiente(
        UUID.randomUUID(),
        125,
        5,
        "Club Social y Deportivo Saavedra",
        new Direccion(
            "Dr. Guillermo Rawson 783",
            "Provincia de Buenos Aires",
            "Argentina"
            ),
        deposito
    );
    DonacionIndependiente donacion3 = new DonacionIndependiente(
        UUID.randomUUID(),
        125,
        50,
        "Rick and Morty SRL.",
        new Direccion(
            "Matheu 2888",
            "Provincia de Buenos Aires",
            "Argentina"
            ),
        deposito
    );

    Camion camion1 = new Camion(
        "PLATON1810",
        1810,
        2000,
        1000,
        true
    );

	@Test
	void creacionDeRuta() throws Exception {
        GestorRuta.getInstance().agregarCamion(camion1);

        ArrayList<DonacionIndependiente> donaciones = new ArrayList<>();
        donaciones.add(donacion1);
        donaciones.add(donacion2);
        donaciones.add(donacion3);

        ArrayList<Ruta> rutas = GestorRuta.getInstance().crearRutas(donaciones);

        assertEquals(1, rutas.size());
        assertEquals(camion1, rutas.getFirst().getCamion());
        assertEquals(4, rutas.getFirst().getParadas().size());
        assertEquals(deposito, rutas.getFirst().getParadas().getFirst().getDireccion());
        assertEquals(donacion1.getDireccionEntidad(), rutas.getFirst().getParadas().get(1).getDireccion());
        assertEquals(donacion2.getDireccionEntidad(), rutas.getFirst().getParadas().get(2).getDireccion());
        assertEquals(donacion3.getDireccionEntidad(), rutas.getFirst().getParadas().get(3).getDireccion());
	}

}
