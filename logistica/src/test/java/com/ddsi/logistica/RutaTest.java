package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;

/** Tests unitarios de Ruta. La estrategia de armado de mapa se mockea con Mockito. */
@ExtendWith(MockitoExtension.class)
class RutaTest {

    private Direccion deposito;
    private Direccion entidadA;
    private Direccion entidadB;
    private Camion camion;

    @BeforeEach
    void setUp() {
        deposito = new Direccion(UUID.randomUUID(), "Mercedes 1951", "CABA", "Argentina");
        entidadA = new Direccion(UUID.randomUUID(), "Av. Medrano 951", "CABA", "Argentina");
        entidadB = new Direccion(UUID.randomUUID(), "Dr. Guillermo Rawson 783", "Buenos Aires", "Argentina");
        camion = new Camion("AB123CD", 20f, 1000f, 3f, true);
    }

    private Entrega entregaA() {
        return new Entrega(new ArrayList<>(), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), entidadA, deposito, 10f, 1f);
    }

    @Test
    void nuevaRuta_tieneUuidPropioYGuardaCamionYParadas() {
        Ruta ruta = new Ruta(new ArrayList<>(), camion, LocalDate.now());

        assertSame(camion, ruta.getCamion());
        assertEquals(0, ruta.getParadas().size());
        assertEquals(false, ruta.getUuid() == null);
    }

    @Test
    void inicio_sinParadas_devuelveNull() {
        Ruta ruta = new Ruta(new ArrayList<>(), camion, LocalDate.now());

        assertNull(ruta.inicio());
    }

    @Test
    void inicio_devuelveElDepositoDeLaPrimeraEntregaDeLaPrimeraParada() {
        Parada parada = new Parada(new ArrayList<>(List.of(entregaA())), entidadA, null);
        Ruta ruta = new Ruta(new ArrayList<>(List.of(parada)), camion, LocalDate.now());

        assertSame(deposito, ruta.inicio());
    }

    @Test
    void crearMapa_armaElLinkConLasDireccionesDeLasParadasEnOrden() {
        Ruta ruta = new Ruta(new ArrayList<>(List.of(
                new Parada(new ArrayList<>(), deposito, null),
                new Parada(new ArrayList<>(), entidadA, null),
                new Parada(new ArrayList<>(), entidadB, null),
                new Parada(new ArrayList<>(), deposito, null))), camion, LocalDate.now());

        String mapa = ruta.crearMapa();

        assertEquals("https://www.google.com/maps/dir/Mercedes+1951/Av.+Medrano+951/Dr.+Guillermo+Rawson+783/Mercedes+1951", mapa);
    }

    @Test
    void sinParadaDeSalida_elDepositoEsElOrigenDelMapaYDelPrimerTramo() {
        Parada paradaA = new Parada(new ArrayList<>(List.of(entregaA())), entidadA, null);
        Parada regreso = new Parada(new ArrayList<>(), deposito, null);
        Ruta ruta = new Ruta(new ArrayList<>(List.of(paradaA, regreso)), camion, LocalDate.now());

        String desdeDeposito = "https://www.google.com/maps/dir/" + deposito.getDireccion().replace(" ", "+") + "/";
        assertTrue(ruta.crearMapa().startsWith(desdeDeposito + entidadA.getDireccion().replace(" ", "+")));
        assertEquals(desdeDeposito + entidadA.getDireccion().replace(" ", "+"), ruta.crearMapaSiguienteTramo());
    }
}