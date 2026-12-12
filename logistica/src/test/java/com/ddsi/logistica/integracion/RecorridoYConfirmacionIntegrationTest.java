package com.ddsi.logistica.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.errors.DisponibilidadYaInformadaException;
import com.ddsi.logistica.errors.ParadaFueraDeOrdenException;
import com.ddsi.logistica.errors.PlazoDeConfirmacionVencidoException;
import com.ddsi.logistica.errors.RutaNoFinalizadaException;
import com.ddsi.logistica.errors.RutaNoIniciadaException;
import com.ddsi.logistica.service.GestorEntrega;
import com.ddsi.logistica.service.GestorRecorrido;

class RecorridoYConfirmacionIntegrationTest {

    private ContextoLogistica ctx;
    private GestorRecorrido gestorRecorrido;
    private Camion camion;
    private Entrega entrega;
    private Ruta ruta;

    @BeforeEach
    void setUp() {
        ctx = new ContextoLogistica();
        gestorRecorrido = new GestorRecorrido(ctx.rutaRepository, ctx.paradaRepository, ctx.camionRepository, ctx.mapper);
        camion = ctx.agregarCamion("AB123CD", 100, 100);
        camion.setDisponible(false); // lo deja así ArmadorDeRuta al asignarle la ruta
        Direccion deposito = new Direccion(UUID.randomUUID(), "Deposito Central 100", "CABA", "Argentina");
        Direccion direccionEntidad = new Direccion(UUID.randomUUID(), "Calle Entidad 22", "CABA", "Argentina");
        DonacionIndependiente donacion = new DonacionIndependiente(UUID.randomUUID(), 10, 1, UUID.randomUUID(), UUID.randomUUID(), "Comedor Esperanza", direccionEntidad, deposito);
        entrega = ctx.rutaConUnaEntrega(camion, deposito, direccionEntidad, "Comedor Esperanza", donacion);
        ruta = entrega.getParada().getRuta();
        // Regreso al depósito (última parada de toda ruta)
        Parada regreso = new Parada(new java.util.ArrayList<>(), deposito, ruta);
        ruta.getParadas().add(regreso);
    }

    private Parada parada(int i) {
        return ruta.getParadas().get(i);
    }

    @Test
    @DisplayName("Al iniciar la ruta la salida del depósito queda visitada y la siguiente es la entidad")
    void iniciarMarcaLaSalida() {
        ctx.gestorRuta.registrarInicioDeRuta(ruta.getUuid());

        assertTrue(parada(0).isVisitada());
        assertEquals(parada(1), ruta.siguienteParada());
        assertTrue(ruta.crearMapaSiguienteTramo().endsWith("Deposito+Central+100/Calle+Entidad+22"));
    }

    @Test
    @DisplayName("Sin iniciar el recorrido no se pueden registrar paradas")
    void sinIniciar() {
        assertThrows(RutaNoIniciadaException.class, () -> gestorRecorrido.registrarVisitaParada(ruta.getUuid(), parada(0).getUuid()));
    }

    @Test
    @DisplayName("Las paradas se registran en orden y visitar la de la entidad no cambia el estado de la entrega")
    void paradasEnOrden() {
        ctx.gestorRuta.registrarInicioDeRuta(ruta.getUuid());

        assertThrows(ParadaFueraDeOrdenException.class, () -> gestorRecorrido.registrarVisitaParada(ruta.getUuid(), parada(2).getUuid()));
        RutaDTO dto = gestorRecorrido.registrarVisitaParada(ruta.getUuid(), parada(1).getUuid());

        assertTrue(parada(1).isVisitada());
        assertEquals(Estado.EN_TRASLADO, entrega.getEstado());
        assertEquals(parada(2).getUuid(), dto.getSiguienteParada());
        assertEquals(parada(1).getUuid(), dto.getUltimaParadaVisitada());
        assertFalse(dto.isFinalizada());
    }

    @Test
    @DisplayName("Solo al volver al depósito el chofer informa la disponibilidad del camión, y una sola vez")
    void disponibilidadAlFinalizar() {
        ctx.gestorRuta.registrarInicioDeRuta(ruta.getUuid());
        gestorRecorrido.registrarVisitaParada(ruta.getUuid(), parada(1).getUuid());
        assertThrows(RutaNoFinalizadaException.class, () -> gestorRecorrido.informarDisponibilidadCamion(ruta.getUuid(), true));

        gestorRecorrido.registrarVisitaParada(ruta.getUuid(), parada(2).getUuid());
        RutaDTO dto = gestorRecorrido.informarDisponibilidadCamion(ruta.getUuid(), true);

        assertTrue(dto.isFinalizada());
        assertEquals(Boolean.TRUE, dto.getCamionDisponibleAlFinalizar());
        assertTrue(camion.getDisponible());
        assertNull(gestorRecorrido.getMapaSiguienteTramo(ruta.getUuid()));
        assertThrows(DisponibilidadYaInformadaException.class, () -> gestorRecorrido.informarDisponibilidadCamion(ruta.getUuid(), false));
    }

    @Test
    @DisplayName("La entidad confirma con varias fotos el día de llegada")
    void confirmacionConVariasFotos() {
        ctx.gestorRuta.registrarInicioDeRuta(ruta.getUuid());
        gestorRecorrido.registrarVisitaParada(ruta.getUuid(), parada(1).getUuid());

        ctx.gestorEntrega.registrarEntregaExitosa(entrega.getUuid(), List.of("https://foto-1", "https://foto-2"));

        assertEquals(Estado.ENTREGADA, entrega.getEstado());
        assertEquals(List.of("https://foto-1", "https://foto-2"),
                ctx.notificaciones.get(ctx.notificaciones.size() - 1).getFotos());
    }

    @Test
    @DisplayName("Si la entidad no confirma el día de llegada, la entrega pasa a NO_RECIBIDA y ya no se puede confirmar")
    void sinConfirmacionPasaANoRecibida() {
        ctx.gestorRuta.registrarInicioDeRuta(ruta.getUuid());
        gestorRecorrido.registrarVisitaParada(ruta.getUuid(), parada(1).getUuid());
        ctx.notificaciones.clear();
        org.mockito.Mockito.when(ctx.entregaRepository.findByEstado(Estado.EN_TRASLADO))
                .thenAnswer(inv -> ctx.entregas.values().stream().filter(e -> e.getEstado() == Estado.EN_TRASLADO).toList());

        // Mismo día: todavía está en plazo
        assertEquals(0, ctx.gestorEntrega.registrarEntregasNoConfirmadas(LocalDateTime.now()));
        assertEquals(Estado.EN_TRASLADO, entrega.getEstado());

        // Día siguiente
        assertTrue(entrega.plazoDeConfirmacionVencido(LocalDateTime.now().plusDays(1)));
        assertEquals(1, ctx.gestorEntrega.registrarEntregasNoConfirmadas(LocalDateTime.now().plusDays(1)));

        assertEquals(Estado.NO_RECIBIDA, entrega.getEstado());
        assertEquals(TipoNotificacion.ENTREGA_FALLIDA, ctx.notificaciones.get(0).getTipoNotificacion());
        assertEquals(GestorEntrega.JUSTIFICACION_SIN_CONFIRMACION, ctx.notificaciones.get(0).getJustificacion());
    }

    @Test
    @DisplayName("Confirmar después del día de llegada -> PlazoDeConfirmacionVencidoException")
    void confirmacionFueraDePlazo() {
        ctx.gestorRuta.registrarInicioDeRuta(ruta.getUuid());
        ruta.setFecha(LocalDate.now().minusDays(1)); // ruta de ayer, la parada nunca se registró

        assertThrows(PlazoDeConfirmacionVencidoException.class,
                () -> ctx.gestorEntrega.registrarEntregaExitosa(entrega.getUuid(), List.of("https://foto")));
        assertEquals(Estado.EN_TRASLADO, entrega.getEstado());
    }
}
