package com.ddsi.logistica.integracion;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.service.OptimizadorRutaService;

/**
 * CASO DE USO: "Donaciones pide armar las rutas (RabbitMQ) -> Logística agrupa en entregas, asigna camiones y crea rutas"
 *
 * Es el caso con más alternativas de Logística: agrupar donaciones por entidad, partir una entrega que no entra en
 * ningún camión, repartir entregas entre camiones, camiones no disponibles, donaciones imposibles de transportar.
 *
 * Integran (REALES): GestorRuta + GestorEntrega + GestorCamion + GestorDireccion + CalculoDeRutaAleatoria + Mapper + dominio.
 * Mocks: repositorios de Mongo (en memoria) y OptimizadorRutaService (que llama a Valhalla por internet): como
 * CalculoDeRutaAleatoria hace "new OptimizadorRutaService()", se lo reemplaza con Mockito.mockConstruction.
 */
class CreacionDeRutasIntegrationTest {

    private ContextoLogistica ctx;
    private Direccion deposito;

    @BeforeEach
    void setUp() {
        ctx = new ContextoLogistica();
        deposito = ctx.guardarDireccion(new Direccion(UUID.randomUUID(), "Deposito Central 100", "CABA", "Argentina", -34.6f, -58.4f));
    }

    private Direccion direccionEntidad(String calle) {
        return ctx.guardarDireccion(new Direccion(UUID.randomUUID(), calle, "CABA", "Argentina", -34.7f, -58.5f));
    }

    /** DTO como el que llega de Donaciones: las direcciones vienen como objetos nuevos (deserializados del JSON). */
    private DonacionIndependienteDTO dto(float peso, float volumen, String razonSocial, Direccion entidad) {
        return new DonacionIndependienteDTO(UUID.randomUUID(), peso, volumen, UUID.randomUUID(), UUID.randomUUID(), razonSocial,
                ContextoLogistica.copia(entidad), ContextoLogistica.copia(deposito));
    }

    private DonacionIndependiente donacion(float peso, float volumen, String razonSocial, Direccion entidad) {
        return new DonacionIndependiente(UUID.randomUUID(), peso, volumen, UUID.randomUUID(), UUID.randomUUID(), razonSocial, entidad, deposito);
    }

    /** Reemplaza el optimizador de Valhalla: devuelve depósito -> destinos en el orden dado -> depósito. */
    private MockedConstruction<OptimizadorRutaService> optimizadorSinInternet() {
        return mockConstruction(OptimizadorRutaService.class, (mock, contexto) ->
                when(mock.ordenOptimo(any(), any())).thenAnswer(inv -> {
                    Direccion base = inv.getArgument(0);
                    ArrayList<Direccion> destinos = inv.getArgument(1);
                    ArrayList<Direccion> orden = new ArrayList<>();
                    orden.add(base);
                    orden.addAll(destinos);
                    orden.add(base);
                    return orden;
                }));
    }

    private static long paradasConEntregas(RutaDTO ruta) {
        return ruta.getParadas().stream().filter(p -> !p.getEntregas().isEmpty()).count();
    }

    // ================================================================== crearRutas (flujo completo)

    @Test
    @DisplayName("Dos donaciones a entidades distintas y un camión: una ruta con una parada (con entrega) por entidad")
    void unaRutaConUnaParadaPorEntidad() {
        ctx.agregarCamion("AAA111", 100, 100);
        Direccion entidadA = direccionEntidad("Calle A 1");
        Direccion entidadB = direccionEntidad("Calle B 2");

        try (MockedConstruction<OptimizadorRutaService> _ = optimizadorSinInternet()) {
            ArrayList<RutaDTO> rutas = ctx.gestorRuta.crearRutas(
                    List.of(dto(10, 1, "Entidad A", entidadA), dto(20, 2, "Entidad B", entidadB)));

            assertEquals(1, rutas.size());
            assertEquals("AAA111", rutas.get(0).getCamion().getPatente());
            assertEquals(2, paradasConEntregas(rutas.get(0)));
        }
        assertEquals(2, ctx.entregas.size());
        assertTrue(ctx.entregas.values().stream().allMatch(e -> e.getParada() != null && e.getEstado() == Estado.PENDIENTE));
    }

    @Test
    @DisplayName("Los camiones no disponibles no reciben rutas")
    void ignoraCamionesNoDisponibles() {
        ctx.agregarCamion("OCUPADO", 100, 100).setDisponible(false);
        ctx.agregarCamion("LIBRE01", 100, 100);

        try (MockedConstruction<OptimizadorRutaService> _ = optimizadorSinInternet()) {
            ArrayList<RutaDTO> rutas = ctx.gestorRuta.crearRutas(List.of(dto(10, 1, "Entidad A", direccionEntidad("Calle A 1"))));

            assertEquals(1, rutas.size());
            assertEquals("LIBRE01", rutas.get(0).getCamion().getPatente());
        }
    }

    @Test
    @DisplayName("Si un camión no alcanza para todas las entregas, las demás se reparten en otro camión")
    void repartoEntreCamiones() {
        ctx.agregarCamion("AAA111", 100, 100);
        ctx.agregarCamion("BBB222", 100, 100);

        try (MockedConstruction<OptimizadorRutaService> _ = optimizadorSinInternet()) {
            ArrayList<RutaDTO> rutas = ctx.gestorRuta.crearRutas(List.of(
                    dto(60, 1, "Entidad A", direccionEntidad("Calle A 1")),
                    dto(60, 1, "Entidad B", direccionEntidad("Calle B 2"))));

            assertEquals(2, rutas.size());
            assertEquals(List.of("AAA111", "BBB222"), rutas.stream().map(r -> r.getCamion().getPatente()).toList());
            assertTrue(rutas.stream().allMatch(r -> paradasConEntregas(r) == 1));
        }
    }

    /**
     * [POSIBLE BUG] Direccion no tiene equals/hashCode, y armarEntregas agrupa con un HashMap<Direccion, ...>.
     * GestorDireccion.getDireccion devuelve un objeto distinto en cada consulta a Mongo, así que dos donaciones
     * a la MISMA entidad (mismo uuid de dirección) no se agrupan: se arman dos entregas, dos paradas y el camión
     * visita dos veces la misma dirección. Se espera una sola entrega con las dos donaciones.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Dos donaciones a la misma entidad deberían armar UNA sola entrega")
    void mismaEntidadUnaSolaEntrega() {
        ctx.agregarCamion("AAA111", 100, 100);
        Direccion entidad = direccionEntidad("Calle A 1");

        try (MockedConstruction<OptimizadorRutaService> _ = optimizadorSinInternet()) {
            ctx.gestorRuta.crearRutas(List.of(dto(10, 1, "Entidad A", entidad), dto(15, 1, "Entidad A", entidad)));
        }

        assertEquals(1, ctx.entregas.size(), "Se armó una entrega por donación en vez de agruparlas por entidad");
        assertEquals(2, ctx.entregas.values().iterator().next().getDonaciones().size());
    }

    /**
     * [A REVISAR] Si en este momento no hay ningún camión disponible (todos en ruta o sin cargar), crearRutas lanza
     * NoHayCamionesQuePuedanLlevarLasDonaciones, igual que si la donación fuera imposible de transportar. Como
     * "no disponible" es transitorio, quizás las entregas deberían quedar PENDIENTES para la corrida siguiente.
     * Si el equipo decide que lanzar excepción es lo correcto, borren o inviertan este test.
     */
    @Test
    @DisplayName("[A REVISAR] Sin camiones disponibles no debería explotar: las entregas quedan pendientes")
    void sinCamionesDisponibles() {
        try (MockedConstruction<OptimizadorRutaService> _ = optimizadorSinInternet()) {
            assertDoesNotThrow(() -> ctx.gestorRuta.crearRutas(List.of(dto(10, 1, "Entidad A", direccionEntidad("Calle A 1")))));
        }
    }

    // ================================================================== armarEntregas (agrupar y partir)

    @Test
    @DisplayName("Donaciones de una misma entidad que entran juntas en un camión forman una sola entrega con peso y volumen sumados")
    void entreganJuntas() {
        ctx.agregarCamion("AAA111", 100, 100);
        Direccion entidad = direccionEntidad("Calle A 1");

        ArrayList<Entrega> entregas = ctx.armadorDeEntregas.armarEntregas(new ArrayList<>(List.of(
                donacion(30, 2, "Entidad A", entidad), donacion(20, 3, "Entidad A", entidad))));

        assertEquals(1, entregas.size());
        assertEquals(50f, entregas.get(0).getPeso());
        assertEquals(5f, entregas.get(0).getVolumen());
        assertEquals(Estado.PENDIENTE, entregas.get(0).getEstado());
        assertEquals(deposito, entregas.get(0).getDireccionDeposito());
    }

    @Test
    @DisplayName("Si las donaciones de una entidad no entran juntas en ningún camión se parten en varias entregas")
    void sePartenEnVariasEntregas() {
        ctx.agregarCamion("AAA111", 100, 100);
        Direccion entidad = direccionEntidad("Calle A 1");

        ArrayList<Entrega> entregas = ctx.armadorDeEntregas.armarEntregas(new ArrayList<>(List.of(
                donacion(60, 1, "Entidad A", entidad), donacion(60, 1, "Entidad A", entidad))));

        assertEquals(2, entregas.size());
        assertTrue(entregas.stream().allMatch(e -> e.getPeso() == 60f && e.getDonaciones().size() == 1));
    }

    @Test
    @DisplayName("Entregas pendientes: solo se devuelven las que están en estado PENDIENTE")
    void soloPendientes() {
        ctx.agregarCamion("AAA111", 100, 100);
        Direccion entidad = direccionEntidad("Calle A 1");
        ArrayList<Entrega> armadas = ctx.armadorDeEntregas.armarEntregas(new ArrayList<>(List.of(donacion(10, 1, "Entidad A", entidad))));
        armadas.get(0).setEstadoEntrega(Estado.ENTREGADA);

        assertTrue(ctx.gestorEntrega.obtenerEntregasPendientes().isEmpty());
        assertNotNull(ctx.entregas.get(armadas.get(0).getUUID()));
    }
}
