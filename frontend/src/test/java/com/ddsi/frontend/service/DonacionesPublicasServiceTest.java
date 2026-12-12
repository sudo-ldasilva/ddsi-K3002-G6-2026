package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.Categoria;
import com.ddsi.frontend.client.DonacionesApiDTOs.DonacionIndependiente;
import com.ddsi.frontend.client.DonacionesApiDTOs.Subcategoria;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.DireccionLogistica;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.model.DonacionEntregada;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Las tarjetas de donaciones entregadas muestran la foto del bien, nunca la de recepción. */
class DonacionesPublicasServiceTest {

    private final LogisticaClient logistica = mock(LogisticaClient.class);
    private final DonacionesClient donaciones = mock(DonacionesClient.class);
    private final DonacionesPublicasService servicio = new DonacionesPublicasService(logistica, donaciones);

    private static final DireccionLogistica DESTINO =
            new DireccionLogistica(UUID.randomUUID(), "Calle 1", "CABA", "Argentina", -34.6, -58.4);

    private static DonacionIndependiente independiente(UUID uuid, List<String> fotos) {
        return new DonacionIndependiente(uuid, 7L, UUID.randomUUID(), 3, "ENTREGADA", LocalDate.of(2026, 12, 1),
                null, null, UUID.randomUUID(), fotos);
    }

    @Test
    void usaLaFotoDelBienYNoLaDeRecepcion() {
        UUID conFoto = UUID.randomUUID();
        UUID sinFoto = UUID.randomUUID();
    // public record Entrega(UUID uuid, List<DonacionEnEntrega> donaciones, String razonSocial, DireccionLogistica direccionEntidad,
    //                       String fotoConfirmacion, String estado, Parada parada) {
        Entrega entrega = new Entrega(
            UUID.randomUUID(),
            List.of(
                new DonacionEnEntrega(conFoto, "Comedor", UUID.randomUUID(), DESTINO, null),
                new DonacionEnEntrega(sinFoto, "Comedor", UUID.randomUUID(), DESTINO, null)
            ),
            "Comedor",
            DESTINO,
            "https://files.catbox.moe/recepcion.jpg",
            "ENTREGADA",
            null
        );
        when(logistica.entregas("ENTREGADA")).thenReturn(List.of(entrega));
        when(donaciones.todasLasIndependientes()).thenReturn(List.of(
                independiente(conFoto, List.of(" https://files.catbox.moe/bien.jpg ", "https://files.catbox.moe/otra.jpg")),
                independiente(sinFoto, List.of())));
        when(donaciones.categorias()).thenReturn(List.of(new Categoria(1L, "Alimentos", true, false)));
        when(donaciones.subcategorias(1L)).thenReturn(List.of(new Subcategoria(7L, "Arroz", "KG", 1L)));

        List<DonacionEntregada> tarjetas = servicio.donacionesEntregadas().donaciones();

        DonacionEntregada a = tarjetas.stream().filter(t -> t.id().equals(conFoto.toString())).findFirst().orElseThrow();
        DonacionEntregada b = tarjetas.stream().filter(t -> t.id().equals(sinFoto.toString())).findFirst().orElseThrow();
        assertEquals("https://files.catbox.moe/bien.jpg", a.fotoUrl());
        assertEquals("Foto de arroz", a.etiquetaFoto());
        assertNull(b.fotoUrl(), "sin foto del bien no se usa la de recepción");
        assertEquals("Sin foto del bien", b.etiquetaFoto());
    }
}
