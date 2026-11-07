package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Rutas.ArmadoDeMapaStrategy;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;

/** Tests unitarios de Ruta. La estrategia de armado de mapa se mockea con Mockito. */
@ExtendWith(MockitoExtension.class)
class RutaTest {

    @Mock
    private ArmadoDeMapaStrategy armadoDeMapa;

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
        return new Entrega(new ArrayList<>(), "Entidad A", entidadA, deposito, 10f, 1f);
    }

    @Test
    void nuevaRuta_tieneUuidPropioYGuardaCamionYParadas() {
        Ruta ruta = new Ruta(new ArrayList<>(), camion);

        assertSame(camion, ruta.getCamion());
        assertEquals(0, ruta.getParadas().size());
        assertEquals(false, ruta.getUUID() == null);
    }

    @Test
    void inicio_sinParadas_devuelveNull() {
        Ruta ruta = new Ruta(new ArrayList<>(), camion);

        assertNull(ruta.inicio());
    }

    @Test
    void inicio_devuelveElDepositoDeLaPrimeraEntregaDeLaPrimeraParada() {
        Parada parada = new Parada(new ArrayList<>(List.of(entregaA())), entidadA, null);
        Ruta ruta = new Ruta(new ArrayList<>(List.of(parada)), camion);

        assertSame(deposito, ruta.inicio());
    }

    @Test
    void crearMapa_lePasaALaEstrategiaLasDireccionesDeLasParadasEnOrden() {
        Ruta ruta = new Ruta(new ArrayList<>(List.of(
                new Parada(new ArrayList<>(), deposito, null),
                new Parada(new ArrayList<>(), entidadA, null),
                new Parada(new ArrayList<>(), entidadB, null),
                new Parada(new ArrayList<>(), deposito, null))), camion);
        when(armadoDeMapa.generarLinkMapa(any())).thenReturn("https://mapa");

        String mapa = ruta.crearMapa(armadoDeMapa);

        assertEquals("https://mapa", mapa);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<ArrayList<String>> direcciones = ArgumentCaptor.forClass(ArrayList.class);
        verify(armadoDeMapa).generarLinkMapa(direcciones.capture());
        assertEquals(List.of("Mercedes 1951", "Av. Medrano 951", "Dr. Guillermo Rawson 783", "Mercedes 1951"),
                direcciones.getValue());
    }
}
