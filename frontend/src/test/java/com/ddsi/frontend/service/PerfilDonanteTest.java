package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.Contacto;
import com.ddsi.frontend.client.DonacionesApiDTOs.Direccion;
import com.ddsi.frontend.client.DonacionesApiDTOs.Documento;
import com.ddsi.frontend.client.DonacionesApiDTOs.DonacionIndependiente;
import com.ddsi.frontend.client.DonacionesApiDTOs.DonanteDetalle;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.IncentivosClient;
import com.ddsi.frontend.panel.Modelos.PerfilDonante;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** "Mi perfil" se arma con los datos del donante logueado en el servicio de donaciones, no con datos fijos. */
class PerfilDonanteTest {

    private final DonacionesClient donaciones = mock(DonacionesClient.class);
    private final DonantePanelService servicio = new DonantePanelService(donaciones, mock(IncentivosClient.class),
            mock(CatalogoService.class), mock(TrasladosService.class));

    private final UUID id = UUID.randomUUID();
    private final UUID direccion = UUID.randomUUID();

    @Test
    void personaHumanaConDireccionYTelefono() {
        when(donaciones.donante(id)).thenReturn(new DonanteDetalle(id, "lucia@frba.utn.edu.ar",
                new Documento("DNI", "40111222"), "HUMANA", "Lucía Da Silva", null, direccion, LocalDate.of(2025, 3, 14)));
        when(donaciones.direccion(direccion)).thenReturn(new Direccion(direccion, "Av. Medrano", null, null, "951", null, 1L));
        when(donaciones.contactos(id)).thenReturn(List.of(
                new Contacto(1L, "lucia@frba.utn.edu.ar", "MAIL"), new Contacto(2L, "1155554444", "WHATSAPP")));

        PerfilDonante perfil = servicio.perfil(id, "otro@sesion.com");

        assertEquals("Lucía Da Silva", perfil.nombre());
        assertEquals("LD", perfil.iniciales());
        assertEquals("DNI 40111222", perfil.documento());
        assertEquals("lucia@frba.utn.edu.ar", perfil.email());
        assertEquals("1155554444", perfil.telefono());
        assertEquals("Av. Medrano 951", perfil.direccion());
        assertEquals("Marzo de 2025", perfil.donanteDesde());
    }

    @Test
    void personaJuridicaUsaLaRazonSocial() {
        when(donaciones.donante(id)).thenReturn(new DonanteDetalle(id, "info@molino.com", new Documento("CUIT", "30712345678"),
                "JURIDICA", null, "Distribuidora El Molino", null, null));
        when(donaciones.contactos(id)).thenReturn(List.of(new Contacto(1L, "1122221111", "TELEFONO")));

        PerfilDonante perfil = servicio.perfil(id, null);

        assertEquals("Distribuidora El Molino", perfil.nombre());
        assertEquals("1122221111", perfil.telefono());
        assertEquals("No informado", perfil.direccion());
        assertEquals("No informado", perfil.donanteDesde()); // sin fecha de alta ni donaciones
    }

    @Test
    void sinFechaDeAltaUsaLaDeSuPrimeraDonacion() {
        when(donaciones.donante(id)).thenReturn(new DonanteDetalle(id, "ana@correo.com", null, "HUMANA", "Ana", null, null, null));
        when(donaciones.todasLasIndependientes()).thenReturn(List.of(
                donacion(id, LocalDate.of(2025, 11, 2)),
                donacion(id, LocalDate.of(2024, 7, 20)),
                donacion(UUID.randomUUID(), LocalDate.of(2020, 1, 1)))); // de otro donante: no cuenta

        assertEquals("Julio de 2024", servicio.perfil(id, null).donanteDesde());
    }

    private static DonacionIndependiente donacion(UUID donante, LocalDate fecha) {
        return new DonacionIndependiente(UUID.randomUUID(), 1L, donante, 1, "EN_DEPOSITO", fecha, null, null,
                UUID.randomUUID(), List.of());
    }

    @Test
    void sinDireccionNiContactosElPerfilSeMuestraIgualConElMailDeLaSesion() {
        when(donaciones.donante(id)).thenReturn(new DonanteDetalle(id, null, null, "HUMANA", "Ana", null, direccion, null));
        when(donaciones.direccion(direccion)).thenThrow(new RestClientException("caído"));
        when(donaciones.contactos(id)).thenThrow(new RestClientException("caído"));

        PerfilDonante perfil = servicio.perfil(id, "ana@correo.com");

        assertEquals("Ana", perfil.nombre());
        assertEquals("ana@correo.com", perfil.email());
        assertEquals("No informado", perfil.documento());
        assertEquals("No informado", perfil.telefono());
        assertEquals("No informado", perfil.direccion());
    }
}
