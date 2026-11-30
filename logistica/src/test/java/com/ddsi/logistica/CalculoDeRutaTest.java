package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.service.ArmadorDeRuta;
import com.ddsi.logistica.service.OptimizadorRutaService;
import com.ddsi.logistica.repository.*;

/**
 * Tests unitarios de ArmadorDeRuta (asignación de entregas a camiones y armado de paradas).
 *
 * El OptimizadorRutaService (que llama por HTTP a Valhalla) está mockeado: estos tests NO usan la red.
 * El optimizador "falso" devuelve: depósito -> destinos (en el orden recibido) -> depósito.
 *
 * IMPORTANTE: requiere que ArmadorDeRuta reciba el optimizador por constructor
 * (public ArmadorDeRuta(OptimizadorRutaService optimizador)).
 */
@ExtendWith(MockitoExtension.class)
class ArmadorDeRutaTest {

    @Mock private OptimizadorRutaService optimizador;
    @Mock private ParadaRepository paradaRepository;
    @Mock private RutaRepository rutaRepository;
    @Mock private EntregaRepository entregaRepository;
    @Mock private CamionRepository camionRepository;

    private ArmadorDeRuta armador;

    private Direccion deposito;
    private Direccion dirA;
    private Direccion dirB;

    @BeforeEach
    void setUp() {
        armador = new ArmadorDeRuta(optimizador, paradaRepository, rutaRepository, entregaRepository, camionRepository);
        deposito = new Direccion(UUID.randomUUID(), "Mercedes 1951", "CABA", "Argentina");
        dirA = new Direccion(UUID.randomUUID(), "Av. Medrano 951", "CABA", "Argentina");
        dirB = new Direccion(UUID.randomUUID(), "Dr. Guillermo Rawson 783", "Buenos Aires", "Argentina");
    }

    private Entrega entrega(Direccion destino, float peso, float volumen) {
        return new Entrega(new ArrayList<>(), "Entidad", UUID.randomUUID(), UUID.randomUUID(), destino, deposito, peso, volumen);
    }

    private Camion camion(String patente, float capacidadVolumen, float capacidadCarga) {
        return new Camion(patente, capacidadVolumen, capacidadCarga, 3f, true);
    }

    /** Configura el optimizador falso: devuelve depósito + destinos recibidos + depósito. */
    private void optimizadorDevuelveDepositoDestinosDeposito() {
        when(optimizador.ordenOptimo(any(), any())).thenAnswer(invocacion -> {
            Direccion base = invocacion.getArgument(0);
            ArrayList<Direccion> destinos = invocacion.getArgument(1);
            ArrayList<Direccion> orden = new ArrayList<>();
            orden.add(base);
            orden.addAll(destinos);
            orden.add(base);
            return orden;
        });
    }

    // ================================================================ casos sin ruta

    @Test
    void sinCamiones_noGeneraRutasYLasEntregasQuedanPendientes() {
        Entrega entrega = entrega(dirA, 10, 1);
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(entrega));

        List<Ruta> rutas = armador.crearRuta(pendientes, new ArrayList<>());

        assertTrue(rutas.isEmpty());
        assertEquals(1, pendientes.size());
        verify(optimizador, never()).ordenOptimo(any(), any());
    }

    @Test
    void sinEntregasPendientes_noGeneraRutas() {
        List<Ruta> rutas = armador.crearRuta(new ArrayList<>(), new ArrayList<>(List.of(camion("AAA111", 20f, 1000f))));

        assertTrue(rutas.isEmpty());
        verify(optimizador, never()).ordenOptimo(any(), any());
    }

    @Test
    void entregaQueNoEntraEnNingunCamion_noSeAsignaYQuedaPendiente() {
        Entrega pesada = entrega(dirA, 5000, 1);
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(pesada));

        List<Ruta> rutas = armador.crearRuta(pendientes, new ArrayList<>(List.of(camion("AAA111", 20f, 1000f))));

        assertTrue(rutas.isEmpty());
        assertEquals(1, pendientes.size());
        assertSame(pesada, pendientes.get(0));
        verify(optimizador, never()).ordenOptimo(any(), any());
    }

    // ================================================================ un camión

    @Test
    void conUnCamionQueSoportaTodo_armaUnaRutaConElDepositoAlInicioYAlFinal() {
        Camion camion = camion("AAA111", 100f, 1000f);
        Entrega e1 = entrega(dirA, 100, 10);
        Entrega e2 = entrega(dirB, 100, 10);
        Entrega e3 = entrega(dirA, 100, 10);
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(e1, e2, e3));
        optimizadorDevuelveDepositoDestinosDeposito();

        List<Ruta> rutas = armador.crearRuta(pendientes, new ArrayList<>(List.of(camion)));

        assertEquals(1, rutas.size());
        Ruta ruta = rutas.get(0);
        assertSame(camion, ruta.getCamion());
        assertTrue(pendientes.isEmpty(), "las entregas asignadas se sacan de las pendientes");

        // paradas: depósito, A, B, depósito
        List<Parada> paradas = ruta.getParadas();
        assertEquals(4, paradas.size());
        assertSame(deposito, paradas.get(0).getDireccion());
        assertSame(dirA, paradas.get(1).getDireccion());
        assertSame(dirB, paradas.get(2).getDireccion());
        assertSame(deposito, paradas.get(3).getDireccion());

        // las dos entregas a A van juntas en la parada de A; la de B en la suya; las del depósito no llevan entregas
        assertEquals(2, paradas.get(1).getEntregas().size());
        assertTrue(paradas.get(1).getEntregas().contains(e1));
        assertTrue(paradas.get(1).getEntregas().contains(e3));
        assertEquals(1, paradas.get(2).getEntregas().size());
        assertTrue(paradas.get(2).getEntregas().contains(e2));
        assertTrue(paradas.get(0).getEntregas().isEmpty());
        assertTrue(paradas.get(3).getEntregas().isEmpty());

        for (Parada parada : paradas) {
            assertSame(ruta, parada.getRuta(), "cada parada conoce su ruta");
        }
        assertSame(paradas.get(1), e1.getParada());
        assertSame(paradas.get(1), e3.getParada());
        assertSame(paradas.get(2), e2.getParada());
    }

    @Test
    void alOptimizar_usaElDepositoDeLasEntregasYLosDestinosSinRepetir() {
        Camion camion = camion("AAA111", 100f, 1000f);
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(
                entrega(dirA, 10, 1), entrega(dirB, 10, 1), entrega(dirA, 10, 1)));
        optimizadorDevuelveDepositoDestinosDeposito();

        armador.crearRuta(pendientes, new ArrayList<>(List.of(camion)));

        ArgumentCaptor<Direccion> base = ArgumentCaptor.forClass(Direccion.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<ArrayList<Direccion>> destinos = ArgumentCaptor.forClass(ArrayList.class);
        verify(optimizador).ordenOptimo(base.capture(), destinos.capture());
        assertSame(deposito, base.getValue());
        assertEquals(2, destinos.getValue().size(), "A y B, sin repetir A");
        assertSame(dirA, destinos.getValue().get(0));
        assertSame(dirB, destinos.getValue().get(1));
    }

    // ================================================================ varios camiones y capacidad

    @Test
    void cuandoNoEntranTodasEnUnCamion_lasQueSobranVanAlSiguienteCamion() {
        Camion camion1 = camion("AAA111", 100f, 150f);
        Camion camion2 = camion("BBB222", 100f, 150f);
        Entrega e1 = entrega(dirA, 100, 1);
        Entrega e2 = entrega(dirB, 100, 1);  // no entra con e1 (200 > 150)
        Entrega e3 = entrega(dirA, 40, 1);   // sí entra con e1 (140 <= 150)
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(e1, e2, e3));
        optimizadorDevuelveDepositoDestinosDeposito();

        List<Ruta> rutas = armador.crearRuta(pendientes, new ArrayList<>(List.of(camion1, camion2)));

        assertEquals(2, rutas.size());
        assertSame(camion1, rutas.get(0).getCamion());
        assertSame(camion2, rutas.get(1).getCamion());
        assertTrue(pendientes.isEmpty());

        // camión 1 lleva e1 y e3 (ambas a A); camión 2 lleva e2 (a B)
        Parada paradaCamion1 = rutas.get(0).getParadas().get(1);
        assertEquals(2, paradaCamion1.getEntregas().size());
        assertTrue(paradaCamion1.getEntregas().contains(e1));
        assertTrue(paradaCamion1.getEntregas().contains(e3));
        Parada paradaCamion2 = rutas.get(1).getParadas().get(1);
        assertEquals(1, paradaCamion2.getEntregas().size());
        assertTrue(paradaCamion2.getEntregas().contains(e2));
    }

    @Test
    void respetaTambienLaCapacidadDeVolumen() {
        Camion camion = camion("AAA111", 15f, 10000f);
        Entrega e1 = entrega(dirA, 1, 10);
        Entrega e2 = entrega(dirB, 1, 10); // volumen total 20 > 15: no entra
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(e1, e2));
        optimizadorDevuelveDepositoDestinosDeposito();

        List<Ruta> rutas = armador.crearRuta(pendientes, new ArrayList<>(List.of(camion)));

        assertEquals(1, rutas.size());
        assertEquals(1, pendientes.size());
        assertSame(e2, pendientes.get(0));
    }

    @Test
    void siSobranCamiones_losQueNoTienenEntregasNoGeneranRuta() {
        Camion camion1 = camion("AAA111", 100f, 1000f);
        Camion camion2 = camion("BBB222", 100f, 1000f);
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(entrega(dirA, 10, 1)));
        optimizadorDevuelveDepositoDestinosDeposito();

        List<Ruta> rutas = armador.crearRuta(pendientes, new ArrayList<>(List.of(camion1, camion2)));

        assertEquals(1, rutas.size());
        assertSame(camion1, rutas.get(0).getCamion());
    }
}
