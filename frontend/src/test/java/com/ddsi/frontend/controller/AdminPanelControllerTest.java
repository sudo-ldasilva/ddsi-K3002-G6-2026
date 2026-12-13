package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.service.AdminPanelService;
import com.ddsi.frontend.service.CatalogoService;
import com.ddsi.frontend.service.ChoferService;
import com.ddsi.frontend.service.DepositosService;
import com.ddsi.frontend.service.RegistroUsuariosService;
import com.ddsi.frontend.service.UbicacionesService;
import com.ddsi.frontend.service.UbicacionesService.Ubicacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.client.HttpClientErrorException;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Tests del formulario de donante de "Registrar usuario": al fallar no se borran los datos y se marcan los campos con error. */
class AdminPanelControllerTest {

    private AdminPanelService servicio;
    private UbicacionesService ubicaciones;
    private AdminPanelController controlador;

    @BeforeEach
    void preparar() {
        servicio = mock(AdminPanelService.class);
        ubicaciones = mock(UbicacionesService.class);
        controlador = new AdminPanelController(mock(DatosPanel.class), mock(LogisticaClient.class),
                mock(DonacionesClient.class), servicio, mock(CatalogoService.class), mock(ChoferService.class),
                ubicaciones, mock(DepositosService.class), mock(RegistroUsuariosService.class));
        when(ubicaciones.paises()).thenReturn(List.of(new Ubicacion("1", "Argentina")));
        when(ubicaciones.paisPorDefecto(anyList())).thenReturn(Optional.of(new Ubicacion("1", "Argentina")));
        when(ubicaciones.provincias(1)).thenReturn(List.of(new Ubicacion("5", "Buenos Aires")));
        when(ubicaciones.ciudades(5L)).thenReturn(List.of(new Ubicacion("50", "CABA")));
    }

    private static Map<String, String> donante() {
        Map<String, String> f = new HashMap<>();
        f.put("tipo", AdminPanelService.HUMANA);
        f.put("tipoDocumento", "DNI");
        f.put("documento", "28456921");
        f.put("nombre", "Ana");
        f.put("apellido", "Pérez");
        f.put("edad", "30");
        f.put("genero", "FEMENINO");
        f.put("email", "ana@correo.com");
        f.put("codigoPais", "+54");
        f.put("telefono", "11 4567 8901");
        f.put("calle", "Medrano");
        f.put("altura", "951");
        f.put("pais", "1");
        f.put("provincia", "5");
        f.put("ciudad", "50");
        return f;
    }

    @Test
    void losErroresDeValidacionConservanLosDatosYMarcanLosCampos() {
        Map<String, String> f = donante();
        f.put("documento", "");
        f.put("email", "no-es-email");
        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = controlador.procesarDonante(f, modelo);

        assertEquals("admin/registrar-usuario", vista);
        assertNull(modelo.get("registrado"));
        Map<?, ?> errores = (Map<?, ?>) modelo.get("erroresCampo");
        assertTrue(errores.containsKey("documento"));
        assertTrue(errores.containsKey("email"));
        assertFalse(errores.containsKey("nombre"));
        Map<?, ?> form = (Map<?, ?>) modelo.get("formDonante");
        assertEquals("Ana", form.get("nombre"));
        assertEquals("Medrano", form.get("calle"));
        assertEquals("1", form.get("pais"));
        assertEquals("5", form.get("provincia"));
        assertEquals("50", form.get("ciudad"));
        assertEquals("1", modelo.get("paisElegido"));
        assertEquals("5", modelo.get("provinciaElegida"));
    }

    @Test
    void elRechazoDelServicioConservaLosDatosYMarcaElEmail() {
        when(servicio.registrarDonante(any())).thenThrow(new HttpClientErrorException(HttpStatus.CONFLICT,
                "Conflict", "{\"message\":\"DonanteYaExistente\"}".getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8));
        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = controlador.procesarDonante(donante(), modelo);

        assertEquals("admin/registrar-usuario", vista);
        assertNull(modelo.get("registrado"));
        Map<?, ?> errores = (Map<?, ?>) modelo.get("erroresCampo");
        assertTrue(errores.containsKey("email"));
        Map<?, ?> form = (Map<?, ?>) modelo.get("formDonante");
        assertEquals("28456921", form.get("documento"));
        assertEquals("ana@correo.com", form.get("email"));
    }
}
