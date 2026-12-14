package com.ddsi.frontend.service;

import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.CamionApi;
import com.ddsi.frontend.client.LogisticaClient.DireccionLogistica;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.client.LogisticaClient.Parada;
import com.ddsi.frontend.client.LogisticaClient.Ruta;
import com.ddsi.frontend.panel.Modelos.PuntoRecorrido;
import com.ddsi.frontend.service.TrasladosService.InfoTraslado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Ruta: depósito -> A -> B -> C -> depósito. Cada donación ve el recorrido solo hasta su parada y el camión
 * está en la última parada con todas sus entregas registradas (entregadas o no recibidas).
 */
class TrasladosServiceTest {

    private static final DireccionLogistica DEPOSITO = direccion("Depósito Central 100", -34.60, -58.40);

    private final LogisticaClient logistica = mock(LogisticaClient.class);
    private final TrasladosService servicio = new TrasladosService(logistica);

    private final UUID donacionA = UUID.randomUUID();
    private final UUID donacionB = UUID.randomUUID();
    private final UUID donacionC = UUID.randomUUID();

    @BeforeEach
    void preparar() {
        when(logistica.mapaDeRuta(any())).thenReturn("https://maps.example/ruta");
    }

    private void rutaConEstados(String estadoA, String estadoB, String estadoC) {
        Parada depositoVuelta = new Parada(UUID.randomUUID(), List.of(), DEPOSITO, null);
        Parada a = parada(donacionA, "Comedor A", direccion("Calle A 1", -34.61, -58.41), estadoA);
        Parada b = parada(donacionB, "Hogar B", direccion("Calle B 2", -34.62, -58.42), estadoB);
        Parada c = parada(donacionC, "Merendero C", direccion("Calle C 3", -34.63, -58.43), estadoC);
        CamionApi camion = new CamionApi();
        camion.patente = "AB123CD";
        when(logistica.rutasDeHoy()).thenReturn(List.of(new Ruta(UUID.randomUUID(),
                List.of(a, b, c, depositoVuelta), camion, LocalDate.now())));
    }

    /** "OMITIDA": el chofer informó que no pasó (entrega NO_RECIBIDA y parada resuelta sin fecha de visita). */
    private Parada parada(UUID donacion, String entidad, DireccionLogistica destino, String estado) {
        boolean omitida = "OMITIDA".equals(estado);
        Entrega entrega = new Entrega(
            UUID.randomUUID(),
            List.of(new DonacionEnEntrega(donacion, entidad, UUID.randomUUID(), destino, DEPOSITO)),
            entidad,
            destino,
            omitida ? "NO_RECIBIDA" : estado,
            null,
            null
        );
        boolean resuelta = omitida || "ENTREGADA".equals(estado) || "NO_RECIBIDA".equals(estado);
        LocalDateTime fechaVisita = resuelta && !omitida ? LocalDateTime.now() : null;
        return new Parada(UUID.randomUUID(), List.of(entrega), destino, null, resuelta, fechaVisita);
    }

    private static DireccionLogistica direccion(String calle, double lat, double lon) {
        return new DireccionLogistica(UUID.randomUUID(), calle, "CABA", "Argentina", lat, lon);
    }

    private static List<String> nombres(List<PuntoRecorrido> recorrido) {
        return recorrido.stream().map(PuntoRecorrido::nombre).toList();
    }

    @Test
    void cadaDonacionVeElRecorridoSoloHastaSuParada() {
        rutaConEstados("EN_TRASLADO", "EN_TRASLADO", "EN_TRASLADO");

        Map<UUID, InfoTraslado> traslados = servicio.porDonacion();

        assertEquals(List.of("Depósito", "Comedor A"), nombres(traslados.get(donacionA).recorrido()));
        assertEquals(List.of("Depósito", "Comedor A", "Hogar B"), nombres(traslados.get(donacionB).recorrido()));
        assertEquals(List.of("Depósito", "Comedor A", "Hogar B", "Merendero C"), nombres(traslados.get(donacionC).recorrido()));
        assertEquals(List.of(0, 1, 2), traslados.get(donacionB).recorrido().stream().map(PuntoRecorrido::orden).toList());
        assertEquals("AB123CD", traslados.get(donacionB).camion());
        assertEquals("Calle B 2, CABA", traslados.get(donacionB).direccion());
    }

    @Test
    void sinParadasVisitadasElCamionEstaEnElDeposito() {
        rutaConEstados("EN_TRASLADO", "EN_TRASLADO", "EN_TRASLADO");

        PuntoRecorrido camion = servicio.porDonacion().get(donacionC).posicionCamion();

        assertTrue(camion.esDeposito());
        assertEquals(-34.60, camion.latitud());
    }

    @Test
    void elCamionEstaEnLaUltimaParadaEntregada() {
        rutaConEstados("ENTREGADA", "EN_TRASLADO", "EN_TRASLADO");

        Map<UUID, InfoTraslado> traslados = servicio.porDonacion();
        PuntoRecorrido camion = traslados.get(donacionC).posicionCamion();

        assertEquals("Comedor A", camion.nombre());
        // Todas las donaciones de la ruta ven la misma posición del camión
        assertEquals(camion, traslados.get(donacionB).posicionCamion());
        List<PuntoRecorrido> recorridoB = traslados.get(donacionB).recorrido();
        assertTrue(recorridoB.get(1).visitada());
        assertFalse(recorridoB.get(2).visitada());
    }

    @Test
    void unaEntregaNoRecibidaTambienCuentaComoParadaVisitada() {
        rutaConEstados("ENTREGADA", "NO_RECIBIDA", "EN_TRASLADO");

        assertEquals("Hogar B", servicio.porDonacion().get(donacionC).posicionCamion().nombre());
    }

    @Test
    void unaParadaOmitidaPorElChoferNoCuentaComoVisitada() {
        rutaConEstados("ENTREGADA", "OMITIDA", "EN_TRASLADO");

        assertEquals("Comedor A", servicio.porDonacion().get(donacionC).posicionCamion().nombre());
    }
}
