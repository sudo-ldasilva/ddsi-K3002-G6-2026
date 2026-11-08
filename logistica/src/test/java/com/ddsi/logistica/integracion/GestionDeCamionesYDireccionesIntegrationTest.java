package com.ddsi.logistica.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.errors.CamionNotFoundException;
import com.ddsi.logistica.dto.CamionDTO;

/**
 * CASO DE USO: "Administrar la flota de camiones" (de la que depende todo el armado de rutas).
 * Integran (REALES): GestorCamion + Camion. Mock: CamionRepository (en memoria).
 */
class GestionDeCamionesYDireccionesIntegrationTest {

    private ContextoLogistica ctx;

    @BeforeEach
    void setUp() {
        ctx = new ContextoLogistica();
    }

    @Test
    @DisplayName("Un camión entra si está disponible, activo y alcanza en peso Y volumen")
    void entraEnAlgunCamion() {
        ctx.agregarCamion("AAA111", 10, 100);                  // 10 m3, 100 kg
        ctx.agregarCamion("BBB222", 100, 10).setDisponible(false);

        assertTrue(ctx.gestorCamion.entraEnAlgunCamion(100, 10));
        assertFalse(ctx.gestorCamion.entraEnAlgunCamion(101, 10), "Se pasa de peso");
        assertFalse(ctx.gestorCamion.entraEnAlgunCamion(10, 11), "Se pasa de volumen");
        assertFalse(ctx.gestorCamion.entraEnAlgunCamion(10, 50), "El único que alcanza en volumen no está disponible");
    }

    @Test
    @DisplayName("Buscar o actualizar un camión inexistente -> CamionNotFoundException")
    void camionInexistente() {
        assertThrows(CamionNotFoundException.class, () -> ctx.gestorCamion.buscarCamion("ZZZ999"));
        assertThrows(CamionNotFoundException.class,
                () -> ctx.gestorCamion.actualizarCamion("ZZZ999", new CamionDTO("ZZZ999", 1, 1, 1, true)));
    }

    @Test
    @DisplayName("Actualizar un camión cambia capacidades, altura y disponibilidad")
    void actualizarCamion() {
        Camion camion = ctx.agregarCamion("AAA111", 10, 100);

        ctx.gestorCamion.actualizarCamion("AAA111", new CamionDTO("AAA111", 20, 200, 4, false));

        assertEquals(20f, camion.getCapacidadVolumen());
        assertEquals(200f, camion.getCapacidadCarga());
        assertEquals(4f, camion.getAltura());
        assertFalse(camion.getDisponible());
    }

    /**
     * [POSIBLE BUG] eliminarCamion hace camion.setActivo(true). Es una baja lógica (el campo se comenta como
     * "Camion eliminado (eliminado lógico)"), así que debería quedar en false. Con true el camión "eliminado"
     * sigue activo y sigue recibiendo rutas.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Eliminar un camión debería dejarlo inactivo y fuera de los disponibles")
    void eliminarCamion() {
        Camion camion = ctx.agregarCamion("AAA111", 10, 100);

        ctx.gestorCamion.eliminarCamion("AAA111");

        assertFalse(camion.getActivo());
        assertTrue(ctx.gestorCamion.getCamionesDisponibles().isEmpty());
    }

    /**
     * [POSIBLE BUG] getCamionesActivos() devuelve camionRepository.findByActivoFalse(): justo los inactivos.
     */
    @Test
    @DisplayName("[POSIBLE BUG] getCamionesActivos debería devolver solo los camiones activos")
    void soloActivos() {
        ctx.agregarCamion("ACTIVO1", 10, 100);
        ctx.agregarCamion("BAJA001", 10, 100).setActivo(false);

        List<Camion> activos = ctx.gestorCamion.getCamionesActivos();

        assertEquals(1, activos.size());
        assertEquals(List.of("ACTIVO1"), activos.stream().map(Camion::getPatente).toList());
    }
}
