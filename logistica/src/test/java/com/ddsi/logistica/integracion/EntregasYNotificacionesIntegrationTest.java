package com.ddsi.logistica.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.NotificacionLogisticaDTO;
import com.ddsi.logistica.errors.EntregaNotFoundException;
import com.ddsi.logistica.errors.RutaNotFoundException;
import com.ddsi.logistica.errors.TransicionDeEstadoDeEntregaNoValidoException;
import com.ddsi.logistica.listeners.ProgresoListener;

/**
 * CASO DE USO: "El camión sale, entrega (o no) y Donaciones se entera"
 *
 * Inicio de ruta, entrega exitosa y entrega fallida cambian el estado de las entregas y dejan una Notificacion
 * guardada. Cuando Donaciones pregunta el progreso por RabbitMQ (ProgresoListener -> GestorRuta.leerNotificaciones)
 * se le devuelven todas y se borran.
 *
 * Integran (REALES): GestorRuta + GestorEntrega + ProgresoListener + Mapper + dominio. Mocks: repositorios (en memoria).
 */
class EntregasYNotificacionesIntegrationTest {

    private ContextoLogistica ctx;
    private Camion camion;
    private Direccion deposito;
    private Direccion direccionEntidad;
    private DonacionIndependiente donacion1;
    private DonacionIndependiente donacion2;
    private Entrega entrega;

    @BeforeEach
    void setUp() {
        ctx = new ContextoLogistica();
        camion = ctx.agregarCamion("AB123CD", 100, 100);
        deposito = new Direccion(UUID.randomUUID(), "Deposito Central 100", "CABA", "Argentina", -34.6f, -58.4f);
        direccionEntidad = new Direccion(UUID.randomUUID(), "Calle Entidad 22", "CABA", "Argentina", -34.7f, -58.5f);
        donacion1 = new DonacionIndependiente(UUID.randomUUID(), 10, 1, UUID.randomUUID(), UUID.randomUUID(), "Comedor Esperanza", direccionEntidad, deposito);
        donacion2 = new DonacionIndependiente(UUID.randomUUID(), 20, 2, UUID.randomUUID(), UUID.randomUUID(), "Comedor Esperanza", direccionEntidad, deposito);
        entrega = ctx.rutaConUnaEntrega(camion, deposito, direccionEntidad, "Comedor Esperanza", donacion1, donacion2);
    }

    private UUID rutaId() {
        return entrega.getParada().getRuta().getUUID();
    }

    // ================================================================== inicio de ruta

    @Test
    @DisplayName("Inicio de ruta: las entregas pasan a EN_TRASLADO y se guarda una notificación INICIO_RUTA con el mapa y el camión")
    void inicioDeRuta() {
        ctx.gestorRuta.registrarInicioDeRuta(rutaId());

        assertEquals(Estado.EN_TRASLADO, entrega.getEstado());
        assertEquals(1, ctx.notificaciones.size());
        Notificacion n = ctx.notificaciones.get(0);
        assertEquals(TipoNotificacion.INICIO_RUTA, n.getTipoNotificacion());
        assertEquals(List.of(donacion1.getUUID(), donacion2.getUUID()), n.getDonacionesIndependientes());
        assertEquals(List.of("Comedor Esperanza"), n.getEntidadBeneficiaria());
        assertEquals("AB123CD", n.getCamion());
        assertTrue(n.getMapa().startsWith("https://www.google.com/maps/dir/"), n.getMapa());
        assertTrue(n.getMapa().contains("Calle+Entidad+22"), n.getMapa());
        assertNull(n.getJustificacion());
    }

    @Test
    @DisplayName("Inicio de ruta: ruta inexistente -> RutaNotFoundException y no se notifica nada")
    void inicioDeRutaInexistente() {
        assertThrows(RutaNotFoundException.class, () -> ctx.gestorRuta.registrarInicioDeRuta(UUID.randomUUID()));

        assertTrue(ctx.notificaciones.isEmpty());
        assertEquals(Estado.PENDIENTE, entrega.getEstado());
    }

    // ================================================================== resultado de la entrega

    @Test
    @DisplayName("Entrega exitosa: pasa a ENTREGADA y se guarda una notificación ENTREGA_EXITOSA con el camión")
    void entregaExitosa() {
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);
        EntregaDTO dto = ctx.gestorEntrega.registrarEntregaExitosa(entrega.getUUID());

        assertEquals(Estado.ENTREGADA, entrega.getEstado());
        assertEquals(Estado.ENTREGADA, dto.getEstado());
        Notificacion n = ctx.notificaciones.get(0);
        assertEquals(TipoNotificacion.ENTREGA_EXITOSA, n.getTipoNotificacion());
        assertEquals(List.of(donacion1.getUUID(), donacion2.getUUID()), n.getDonacionesIndependientes());
        assertEquals("AB123CD", n.getCamion());
        assertNull(n.getJustificacion());
    }

    @Test
    @DisplayName("Entrega fallida: pasa a NO_RECIBIDA y la notificación ENTREGA_FALLIDA lleva la justificación")
    void entregaFallida() {
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);
        ctx.gestorEntrega.registrarEntregaFallida(entrega.getUUID(), "No había nadie en la entidad");

        assertEquals(Estado.NO_RECIBIDA, entrega.getEstado());
        Notificacion n = ctx.notificaciones.get(0);
        assertEquals(TipoNotificacion.ENTREGA_FALLIDA, n.getTipoNotificacion());
        assertEquals("No había nadie en la entidad", n.getJustificacion());
        assertEquals(List.of("Comedor Esperanza"), n.getEntidadBeneficiaria());
    }

    @Test
    @DisplayName("Entrega inexistente (exitosa o fallida) -> EntregaNotFoundException y no se notifica nada")
    void entregaInexistente() {
        assertThrows(EntregaNotFoundException.class, () -> ctx.gestorEntrega.registrarEntregaExitosa(UUID.randomUUID()));
        assertThrows(EntregaNotFoundException.class, () -> ctx.gestorEntrega.registrarEntregaFallida(UUID.randomUUID(), "x"));

        assertTrue(ctx.notificaciones.isEmpty());
    }

    @Test
    @DisplayName("Confirmación de entrega: se guarda la foto; entrega inexistente -> EntregaNotFoundException")
    void confirmacionConFoto() {
        ctx.gestorEntrega.agregarConfirmacionEntrega(entrega.getUUID(), "foto-base64");

        assertEquals("foto-base64", entrega.getFotoConfirmacion());
        assertThrows(EntregaNotFoundException.class, () -> ctx.gestorEntrega.agregarConfirmacionEntrega(UUID.randomUUID(), "x"));
    }

    /**
     * [POSIBLE BUG] Mapper.toDTO(Entrega) construye el EntregaDTO con new EntregaDTO(...), y ese constructor genera un
     * UUID.randomUUID() propio en vez de recibir el de la entrega. Entonces el "uuid" que devuelve la API en
     * GET /entregas/{uuid} (y al registrar el resultado) no es el de la entrega y nunca se puede volver a consultar.
     */
    @Test
    @DisplayName("[POSIBLE BUG] El EntregaDTO debería tener el mismo uuid que la entrega")
    void dtoConElUuidDeLaEntrega() {
        EntregaDTO dto = ctx.gestorEntrega.buscarEntrega(entrega.getUUID());

        assertEquals(entrega.getUUID(), dto.getUUID());
    }

    /**
     * [A REVISAR] Nada impide registrar dos veces el mismo resultado (por ejemplo un doble toque en la app del chofer):
     * se guardan DOS notificaciones ENTREGA_EXITOSA y Donaciones avisaría dos veces al donante; Incentivos recibiría
     * dos veces marcarEntregada (la segunda da "ya entregada").
     */
    @Test
    @DisplayName("[A REVISAR] Registrar dos veces la entrega exitosa no debería generar dos notificaciones")
    void entregaExitosaDosVeces() {
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);
        ctx.gestorEntrega.registrarEntregaExitosa(entrega.getUUID());
        try {
            assertThrows(TransicionDeEstadoDeEntregaNoValidoException.class, () -> ctx.gestorEntrega.registrarEntregaExitosa(entrega.getUUID()));
        } catch (RuntimeException tolerada) {
            // rechazar el segundo registro también es válido
        }

        assertEquals(1, ctx.notificaciones.size());
    }

    @Test
    @DisplayName("[A REVISAR] Iniciar dos veces la misma ruta no debería generar dos notificaciones INICIO_RUTA")
    void inicioDeRutaDosVeces() {
        ctx.gestorRuta.registrarInicioDeRuta(rutaId());
        try {
            ctx.gestorRuta.registrarInicioDeRuta(rutaId());
        } catch (RuntimeException tolerada) {
            // idem
        }

        assertEquals(1, ctx.notificaciones.size());
    }

    // ================================================================== lectura del progreso (RabbitMQ)

    @Test
    @DisplayName("Progreso: Donaciones recibe todas las notificaciones pendientes con su tipo como texto y se borran de Logística")
    void progresoLeeYBorra() {
        ProgresoListener listener = new ProgresoListener(ctx.gestorRuta, "A");
        ctx.gestorRuta.registrarInicioDeRuta(rutaId());
        ctx.gestorEntrega.registrarEntregaFallida(entrega.getUUID(), "Cerrado");

        List<NotificacionLogisticaDTO> progreso = listener.obtenerProgreso(new Message(new byte[0]));

        assertEquals(List.of("INICIO_RUTA", "ENTREGA_FALLIDA"),
                progreso.stream().map(NotificacionLogisticaDTO::getTipoNotificacion).toList());
        assertEquals("Cerrado", progreso.get(1).getJustificacion());
        assertEquals("AB123CD", progreso.get(0).getCamion());
        assertTrue(ctx.notificaciones.isEmpty(), "Después de leerlas deben borrarse");
        assertTrue(listener.obtenerProgreso(new Message(new byte[0])).isEmpty(), "La segunda lectura no repite nada");
    }

    @Test
    @DisplayName("Progreso: sin novedades se responde una lista vacía")
    void progresoSinNovedades() {
        ProgresoListener listener = new ProgresoListener(ctx.gestorRuta, "A");

        assertTrue(listener.obtenerProgreso(new Message(new byte[0])).isEmpty());
    }

    /**
     * Test de CONTRATO con el servicio de Donaciones: Donaciones hace TipoNotificacion.valueOf(texto) con estos
     * nombres exactos (INICIO_RUTA, ENTREGA_EXITOSA, ENTREGA_FALLIDA). Si alguien agrega o renombra un tipo acá
     * sin actualizar Donaciones, ese servicio empieza a fallar. Si agregan un tipo a propósito, actualicen este test
     * y el enum + las strategies de Donaciones.
     */
    @Test
    @DisplayName("Contrato con Donaciones: los tipos de notificación que Logística puede enviar son los que Donaciones conoce")
    void contratoDeTipos() {
        Set<String> tipos = Arrays.stream(TipoNotificacion.values()).map(Enum::name).collect(Collectors.toSet());

        assertEquals(Set.of("INICIO_RUTA", "ENTREGA_EXITOSA", "ENTREGA_FALLIDA"), tipos);
    }
}
