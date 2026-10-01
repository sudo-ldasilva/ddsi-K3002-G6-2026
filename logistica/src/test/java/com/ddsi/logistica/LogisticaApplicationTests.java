package com.ddsi.logistica;

import java.util.ArrayList;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.service.GestorRuta;

@SpringBootTest
class LogisticaApplicationTests {

    @Autowired
    private GestorRuta gestorRuta;

    Direccion deposito = new Direccion(
        "Mercedes 1951",
        "CABA",
        "Argentina"
    );
    DonacionIndependiente donacion1 = new DonacionIndependiente(
        UUID.randomUUID(),
        125,
        50,
        UUID.randomUUID(),
        "Hospital Garrahan",
        new Direccion(
            "Av. Medrano 951", // Capital
            "CABA",
            "Argentina"
            ),
        deposito
    );
    DonacionIndependiente donacion2 = new DonacionIndependiente(
        UUID.randomUUID(),
        125,
        5,
        UUID.randomUUID(),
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
        UUID.randomUUID(),
        "Rick and Morty SRL.",
        new Direccion(
            "Av. Jacinto Peralta Ramos 1434", // Mar del plata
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
        gestorRuta.agregarCamion(camion1);

        ArrayList<DonacionIndependiente> donaciones = new ArrayList<>();
        donaciones.add(donacion1);
        donaciones.add(donacion3);
        donaciones.add(donacion2);

        ArrayList<Ruta> rutas = gestorRuta.crearRutas(donaciones);

        // for (Parada parada : rutas.getFirst().getParadas()) {
        //     System.out.println(parada.getDireccion().getDireccion());
        //     System.out.println(parada.getEntregas().size());
        // }

        assertEquals(1, rutas.size());
        assertEquals(camion1, rutas.getFirst().getCamion());
        assertEquals(5, rutas.getFirst().getParadas().size());
        assertEquals(deposito, rutas.getFirst().getParadas().getFirst().getDireccion());
        assertEquals(deposito, rutas.getFirst().getParadas().getLast().getDireccion());
	}

}
