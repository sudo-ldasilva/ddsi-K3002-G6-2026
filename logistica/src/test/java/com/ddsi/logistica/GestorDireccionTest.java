package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import com.ddsi.logistica.service.GestorDireccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.repository.DireccionRepository;

/** Tests unitarios de GestorDireccion con el repositorio mockeado. */
@ExtendWith(MockitoExtension.class)
class GestorDireccionTest {

    @Mock
    private DireccionRepository direccionRepository;

    private GestorDireccion gestor;
    private UUID uuid;

    @BeforeEach
    void setUp() {
        gestor = new GestorDireccion(direccionRepository);
        uuid = UUID.randomUUID();
    }

    @Test
    void getDireccion_siYaEstaGuardada_devuelveLaGuardada() {
        Direccion guardada = new Direccion(uuid, "Av. Medrano 951", "CABA", "Argentina");
        Direccion recibida = new Direccion(uuid, "Av. Medrano 951", "CABA", "Argentina");
        when(direccionRepository.findById(uuid)).thenReturn(Optional.of(guardada));

        assertSame(guardada, gestor.getDireccion(recibida));
    }

    @Test
    void getDireccion_siNoEstaGuardada_laGuardaYLaDevuelve() {
        Direccion nueva = new Direccion(uuid, "Av. Medrano 951", "CABA", "Argentina");
        when(direccionRepository.findById(uuid)).thenReturn(Optional.empty());
        when(direccionRepository.save(nueva)).thenReturn(nueva);

        assertSame(nueva, gestor.getDireccion(nueva));
        verify(direccionRepository).save(nueva);
    }
}
