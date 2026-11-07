package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ddsi.logistica.domain.Camion.Camion;

/** Tests unitarios de la capacidad de un camión (dominio puro, sin mocks). */
class CamionTest {

    private Camion camion;

    @BeforeEach
    void setUp() {
        // Camion(patente, capacidadVolumen, capacidadCarga, altura, disponible)
        camion = new Camion("AB123CD", 20f, 1000f, 3f, true);
    }

    @Test
    void nuevoCamion_quedaActivo() {
        assertTrue(camion.getActivo());
        assertTrue(camion.getDisponible());
    }

    @Test
    void soportaEntrega_conPesoYVolumenDentroDeLaCapacidad_esTrue() {
        assertTrue(camion.soportaEntrega(500, 10));
    }

    @Test
    void soportaEntrega_justoEnElLimiteDeCapacidad_esTrue() {
        assertTrue(camion.soportaEntrega(1000, 20));
    }

    @Test
    void soportaEntrega_siSePasaDePeso_esFalse() {
        assertFalse(camion.soportaEntrega(1000.5, 10));
    }

    @Test
    void soportaEntrega_siSePasaDeVolumen_esFalse() {
        assertFalse(camion.soportaEntrega(500, 20.5));
    }

    @Test
    void soportaEntrega_siSePasaDePesoYDeVolumen_esFalse() {
        assertFalse(camion.soportaEntrega(2000, 40));
    }
}
