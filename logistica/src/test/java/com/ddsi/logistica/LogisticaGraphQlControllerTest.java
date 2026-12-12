package com.ddsi.logistica;

import com.ddsi.logistica.config.AccesoAdmin;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
import org.springframework.graphql.execution.ErrorType;

import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.errors.CamionNotFoundException;
import com.ddsi.logistica.errors.CamionYaExistenteException;
import com.ddsi.logistica.errors.JustificacionDeEntregaFallidaVaciaException;
import com.ddsi.logistica.errors.TransicionDeEstadoDeEntregaNoValidoException;
import com.ddsi.logistica.graphql.GraphQlExceptionResolver;
import com.ddsi.logistica.graphql.LogisticaGraphQlController;
import com.ddsi.logistica.graphql.input.CamionInput;
import com.ddsi.logistica.graphql.input.DireccionInput;
import com.ddsi.logistica.graphql.input.DonacionIndependienteInput;
import com.ddsi.logistica.service.GestorCamion;
import com.ddsi.logistica.service.GestorEntrega;
import com.ddsi.logistica.service.GestorRuta;

/** Tests unitarios de la capa GraphQL: delega bien en los gestores y traduce errores. */
@ExtendWith(MockitoExtension.class)
class LogisticaGraphQlControllerTest {

    @Mock private GestorCamion gestorCamion;
    @Mock private GestorEntrega gestorEntrega;
    @Mock private GestorRuta gestorRuta;

    private LogisticaGraphQlController controller;

    @BeforeEach
    void setUp() {
        controller = new LogisticaGraphQlController(gestorCamion, gestorEntrega, gestorRuta, new AccesoAdmin(false));
    }

    @Test
    void crearCamion_conviertaElInputYDelegaEnElGestor() {
        CamionDTO esperado = new CamionDTO("AB123CD", 20f, 1000f, 3f, true);
        when(gestorCamion.agregarCamion(any(CamionDTO.class))).thenReturn(esperado);

        CamionDTO resultado = controller.crearCamion(new CamionInput("AB123CD", 20, 1000, 3, true));

        ArgumentCaptor<CamionDTO> captor = ArgumentCaptor.forClass(CamionDTO.class);
        verify(gestorCamion).agregarCamion(captor.capture());
        assertEquals("AB123CD", captor.getValue().getPatente());
        assertEquals(20f, captor.getValue().getCapacidadVolumen());
        assertEquals(1000f, captor.getValue().getCapacidadCarga());
        assertEquals(3f, captor.getValue().getAltura());
        assertTrue(captor.getValue().getDisponible());
        assertEquals(esperado, resultado);
    }

    @Test
    void generarRutas_convierteLasDonacionesConSusDirecciones() {
        UUID dirEntidad = UUID.randomUUID();
        UUID dirDeposito = UUID.randomUUID();
        UUID donacion = UUID.randomUUID();
        UUID entidad = UUID.randomUUID();
        when(gestorRuta.crearRutas(any())).thenReturn(new ArrayList<>());

        controller.generarRutas(List.of(new DonacionIndependienteInput(
                donacion, 10, 2, "Entidad SA", entidad, UUID.randomUUID(),
                new DireccionInput(dirEntidad, "Calle 1", "CABA", "AR", -34.6, -58.4),
                new DireccionInput(dirDeposito, "Calle 2", "CABA", "AR", null, null))));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<DonacionIndependienteDTO>> captor = ArgumentCaptor.forClass(List.class);
        verify(gestorRuta).crearRutas(captor.capture());
        DonacionIndependienteDTO dto = captor.getValue().getFirst();
        assertEquals(donacion, dto.getUuid());
        assertEquals(10f, dto.getPeso());
        assertEquals("Entidad SA", dto.getRazonSocial());
        assertEquals(dirEntidad, dto.getDireccionEntidad().getUuid());
        assertEquals(-34.6f, dto.getDireccionEntidad().getLatitud());
        assertEquals(0f, dto.getDireccionDeposito().getLatitud()); // sin coordenadas -> 0
    }

    @Test
    void registrarEntregaFallida_justificacionVacia_lanzaExcepcionSinLlamarAlGestor() {
        UUID uuid = UUID.randomUUID();

        assertThrows(JustificacionDeEntregaFallidaVaciaException.class,
                () -> controller.registrarEntregaFallida(uuid, "   "));

        verify(gestorEntrega, never()).registrarEntregaFallida(any(), anyString());
    }

    @Test
    void erroresDeDominio_seTraducenAlTipoDeErrorCorrecto() {
        assertEquals(ErrorType.NOT_FOUND, GraphQlExceptionResolver.tipoDeError(new CamionNotFoundException()));
        assertEquals(ErrorType.BAD_REQUEST, GraphQlExceptionResolver.tipoDeError(new CamionYaExistenteException()));
        assertEquals(ErrorType.BAD_REQUEST,
                GraphQlExceptionResolver.tipoDeError(new TransicionDeEstadoDeEntregaNoValidoException()));
        assertNull(GraphQlExceptionResolver.tipoDeError(new IllegalStateException("inesperado")));
    }
}
