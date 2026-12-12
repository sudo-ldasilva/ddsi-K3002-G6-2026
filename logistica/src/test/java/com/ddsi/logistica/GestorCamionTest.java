package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.ddsi.logistica.service.GestorCamion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.errors.CamionConChoferException;
import com.ddsi.logistica.errors.CamionNotFoundException;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.CamionRepository;

/** Tests unitarios de GestorCamion con el repositorio mockeado (sin MongoDB). */
@ExtendWith(MockitoExtension.class)
class GestorCamionTest {

    @Mock private CamionRepository camionRepository;
    private Mapper mapper;

    private GestorCamion gestor;
    private Camion camion;

    @BeforeEach
    void setUp() {
        mapper = new Mapper();
        gestor = new GestorCamion(camionRepository, mapper);
        camion = new Camion("AB123CD", 20f, 1000f, 3f, true);
    }

    @Test
    void buscarCamion_inexistente_lanzaCamionNotFound() {
        when(camionRepository.findById("ZZZ999")).thenReturn(Optional.empty());

        assertThrows(CamionNotFoundException.class, () -> gestor.buscarCamion("ZZZ999"));
    }

    @Test
    void camionNuevo_noTieneChofer() {
        assertEquals(null, camion.getEmail());
        assertFalse(camion.tieneChofer());
    }

    @Test
    void asignarChofer_guardaElMailNormalizado() {
        when(camionRepository.findById("AB123CD")).thenReturn(Optional.of(camion));
        when(camionRepository.save(camion)).thenReturn(camion);

        CamionDTO actualizado = gestor.asignarChofer("AB123CD", "  Chofer@Correo.com ");

        assertEquals("chofer@correo.com", actualizado.getEmail());
        assertTrue(camion.tieneChofer());
    }

    @Test
    void asignarChofer_conOtroChoferYaAsignado_lanzaCamionConChoferYNoGuarda() {
        camion.setEmail("otro@correo.com");
        when(camionRepository.findById("AB123CD")).thenReturn(Optional.of(camion));

        assertThrows(CamionConChoferException.class, () -> gestor.asignarChofer("AB123CD", "nuevo@correo.com"));

        verify(camionRepository, never()).save(any());
    }

    @Test
    void asignarChofer_aUnCamionDadoDeBaja_lanzaCamionNotFound() {
        camion.setActivo(false);
        when(camionRepository.findById("AB123CD")).thenReturn(Optional.of(camion));

        assertThrows(CamionNotFoundException.class, () -> gestor.asignarChofer("AB123CD", "chofer@correo.com"));
    }

    @Test
    void asignarChofer_sinMail_dejaElCamionSinChofer() {
        camion.setEmail("chofer@correo.com");
        when(camionRepository.findById("AB123CD")).thenReturn(Optional.of(camion));
        when(camionRepository.save(camion)).thenReturn(camion);

        gestor.asignarChofer("AB123CD", null);

        assertFalse(camion.tieneChofer());
    }

    @Test
    void actualizarCamion_conservaElChoferAsignado() {
        camion.setEmail("chofer@correo.com");
        when(camionRepository.findById("AB123CD")).thenReturn(Optional.of(camion));
        when(camionRepository.save(camion)).thenReturn(camion);

        CamionDTO actualizado = gestor.actualizarCamion("AB123CD", new CamionDTO("AB123CD", 1f, 1f, 1f, true));

        assertEquals("chofer@correo.com", actualizado.getEmail());
    }

    @Test
    void actualizarCamion_copiaLosDatosNuevosYGuarda() {
        Camion nuevo = new Camion("AB123CD", 30f, 2500f, 4f, false);
        when(camionRepository.findById("AB123CD")).thenReturn(Optional.of(camion));
        when(camionRepository.save(camion)).thenReturn(camion);

        CamionDTO actualizado = gestor.actualizarCamion("AB123CD", mapper.toDTO(nuevo));

        assertEquals(30f, actualizado.getCapacidadVolumen());
        assertEquals(2500f, actualizado.getCapacidadCarga());
        assertEquals(4f, actualizado.getAltura());
        assertFalse(actualizado.getDisponible());
    }

    @Test
    void actualizarCamion_inexistente_lanzaCamionNotFoundYNoGuarda() {
        when(camionRepository.findById("ZZZ999")).thenReturn(Optional.empty());

        assertThrows(CamionNotFoundException.class,
                () -> gestor.actualizarCamion("ZZZ999", new CamionDTO("ZZZ999", 1f, 1f, 1f, true)));

        verify(camionRepository, never()).save(any());
    }

    @Test
    void eliminarCamion_haceUnaBajaLogicaYElCamionDejaDeEstarActivo() {
        when(camionRepository.findById("AB123CD")).thenReturn(Optional.of(camion));
        when(camionRepository.save(camion)).thenReturn(camion);

        CamionDTO _ = gestor.eliminarCamion("AB123CD");

        assertFalse(camionRepository.findById("AB123CD").get().getActivo(), "un camión eliminado no debe quedar activo (sino sigue entrando en las rutas)");
        verify(camionRepository).save(camion);
        verify(camionRepository, never()).deleteById(any());
    }

    @Test
    void getCamionesDisponibles_pideSoloLosDisponiblesYActivos() {
        when(camionRepository.findByDisponibleTrueAndActivoTrue()).thenReturn(List.of(camion));

        assertEquals(List.of(camion), gestor.getCamionesDisponibles());
    }

    @Test
    void entraEnAlgunCamion_consultaAlRepositorioConPesoYVolumenEnEseOrden() {
        when(camionRepository
                .existsByActivoTrueAndCapacidadCargaGreaterThanEqualAndCapacidadVolumenGreaterThanEqual(500.0, 12.0))
                .thenReturn(true);

        assertTrue(gestor.entraEnAlgunCamion(500.0, 12.0));
    }
}
