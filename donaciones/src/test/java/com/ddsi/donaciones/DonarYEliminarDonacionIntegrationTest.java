package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.BienDonadoPerecedero;
import com.ddsi.donaciones.domain.Donacion.BienDonadoUsable;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.dto.BienDonadoDTO;
import com.ddsi.donaciones.dto.DireccionRequestDTO;
import com.ddsi.donaciones.dto.DonacionRequestDTO;
import com.ddsi.donaciones.dto.DonacionResponseDTO;
import com.ddsi.donaciones.errors.BienNotFoundException;
import com.ddsi.donaciones.errors.CiudadNotFoundException;
import com.ddsi.donaciones.errors.DonacionNotFoundException;
import com.ddsi.donaciones.errors.DonacionYaSegmentadaException;
import com.ddsi.donaciones.errors.DonanteNotFoundException;
import com.ddsi.donaciones.errors.UnprocessableEntityException;

/**
 * CASO DE USO: "Un donante dona / modifica / elimina una donación"
 *
 * Alternativas: bien normal / usable / perecedero, bien inexistente, donante inexistente,
 * dirección con ciudad inexistente, datos inválidos, donación ya segmentada, donación inexistente.
 *
 * Integran: GestorDonaciones + dominio + Mapper (reales)  |  Mocks: repositorios y otros gestores.
 */
class DonarYEliminarDonacionIntegrationTest {

    private ContextoDonaciones ctx;
    private PersonaHumana donante;
    private Bien bienNormal;
    private Bien bienUsable;
    private Bien bienPerecedero;
    private final DireccionRequestDTO direccionRequest = new DireccionRequestDTO("Deposito", null, null, "1", null, 1L);

    @BeforeEach
    void setUp() {
        ctx = new ContextoDonaciones();
        donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");

        bienNormal = Fixtures.bien(1, Fixtures.subcategoria(1, "Mesa", false, false));
        bienUsable = Fixtures.bien(2, Fixtures.subcategoria(2, "Ropa", false, true));
        bienPerecedero = Fixtures.bien(3, Fixtures.subcategoria(3, "Tomate", true, false));

        when(ctx.bienRepository.findById(1L)).thenReturn(Optional.of(bienNormal));
        when(ctx.bienRepository.findById(2L)).thenReturn(Optional.of(bienUsable));
        when(ctx.bienRepository.findById(3L)).thenReturn(Optional.of(bienPerecedero));
        when(ctx.gestorDirecciones.registrarDireccion(any(DireccionRequestDTO.class)))
                .thenReturn(Fixtures.direccion("Deposito", "1"));
        when(ctx.gestorDonantes.obtenerDonante(donante.getId())).thenReturn(donante);
    }

    private DonacionRequestDTO request(BienDonadoDTO... bienes) {
        return new DonacionRequestDTO(direccionRequest, donante.getId(), "Una donación", List.of(bienes));
    }

    // ------------------------------------------------------------------ donar

    @Test
    @DisplayName("Donar: según la categoría se crea el tipo de bien correcto (normal / usable / perecedero)")
    void donarCreaCadaTipoDeBien() {
        LocalDate vence = LocalDate.now().plusDays(10);
        DonacionRequestDTO request = request(
                new BienDonadoDTO(2, null, 1L, null, null),
                new BienDonadoDTO(3, null, 2L, null, true),
                new BienDonadoDTO(4, null, 3L, vence, null));

        DonacionResponseDTO respuesta = ctx.gestor.donar(request);

        ArgumentCaptor<Donacion> captor = ArgumentCaptor.forClass(Donacion.class);
        verify(ctx.donacionRepository).save(captor.capture());
        List<BienDonado> bienes = captor.getValue().getBienes();
        assertEquals(3, bienes.size());
        assertEquals(BienDonado.class, bienes.get(0).getClass());
        assertEquals(BienDonadoUsable.class, bienes.get(1).getClass());
        assertTrue(((BienDonadoUsable) bienes.get(1)).getEsUsado());
        assertEquals(BienDonadoPerecedero.class, bienes.get(2).getClass());
        assertEquals(vence, ((BienDonadoPerecedero) bienes.get(2)).getFechaVencimiento());
        assertEquals(LocalDate.now(), captor.getValue().getFecha());
        assertNotNull(respuesta);
        assertEquals(donante.getId(), respuesta.getDonante());
    }

    @Test
    @DisplayName("Donar: si algún bien no existe -> BienNotFoundException y no se guarda nada")
    void donarBienInexistente() {
        when(ctx.bienRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BienNotFoundException.class,
                () -> ctx.gestor.donar(request(new BienDonadoDTO(1, null, 1L, null, null), new BienDonadoDTO(1, null, 99L, null, null))));

        verify(ctx.donacionRepository, never()).save(any(Donacion.class));
    }

    @Test
    @DisplayName("Donar: si el donante no existe -> DonanteNotFoundException y no se guarda nada")
    void donarDonanteInexistente() {
        when(ctx.gestorDonantes.obtenerDonante(any(UUID.class))).thenThrow(new DonanteNotFoundException());

        assertThrows(DonanteNotFoundException.class,
                () -> ctx.gestor.donar(request(new BienDonadoDTO(1, null, 1L, null, null))));

        verify(ctx.donacionRepository, never()).save(any(Donacion.class));
    }

    @Test
    @DisplayName("Donar: si la ciudad de la dirección de depósito no existe, el error se propaga")
    void donarCiudadInexistente() {
        when(ctx.gestorDirecciones.registrarDireccion(any(DireccionRequestDTO.class)))
                .thenThrow(new CiudadNotFoundException());

        assertThrows(CiudadNotFoundException.class,
                () -> ctx.gestor.donar(request(new BienDonadoDTO(1, null, 1L, null, null))));

        verify(ctx.donacionRepository, never()).save(any(Donacion.class));
    }

    @Test
    @DisplayName("Donar: sin bienes -> UnprocessableEntityException")
    void donarSinBienes() {
        assertThrows(UnprocessableEntityException.class, () -> ctx.gestor.donar(request()));
        verify(ctx.donacionRepository, never()).save(any(Donacion.class));
    }

    @Test
    @DisplayName("Donar: cantidad 0 o negativa -> UnprocessableEntityException")
    void donarCantidadInvalida() {
        assertThrows(UnprocessableEntityException.class,
                () -> ctx.gestor.donar(request(new BienDonadoDTO(0, null, 1L, null, null))));
    }

    @Test
    @DisplayName("Donar: bien perecedero sin fecha de vencimiento -> UnprocessableEntityException")
    void donarPerecederoSinVencimiento() {
        assertThrows(UnprocessableEntityException.class,
                () -> ctx.gestor.donar(request(new BienDonadoDTO(1, null, 3L, null, null))));
    }

    /**
     * [POSIBLE BUG]
     * GestorDonaciones.donar() hace new BienDonadoUsable(cantidad, bien, dto.getEsUsado()) y el
     * tercer parámetro es un boolean primitivo. Si el cliente no manda "esUsado" (null) hay un
     * auto-unboxing -> NullPointerException (HTTP 500) en lugar de un 422 como el resto de las validaciones.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Donar: bien usable sin indicar esUsado debería dar UnprocessableEntityException (no NullPointerException)")
    void donarUsableSinEsUsado() {
        assertThrows(UnprocessableEntityException.class,
                () -> ctx.gestor.donar(request(new BienDonadoDTO(1, null, 2L, null, null))));
    }

    // ------------------------------------------------------------------ actualizar

    @Test
    @DisplayName("Actualizar: reemplaza los bienes y la descripción de una donación no segmentada")
    void actualizarOk() {
        Donacion existente = Fixtures.donacion(donante, new BienDonado(1, bienNormal, null));
        when(ctx.donacionRepository.findById(existente.getUuid())).thenReturn(Optional.of(existente));

        ctx.gestor.actualizarDonacion(existente.getUuid(),
                request(new BienDonadoDTO(5, null, 1L, null, null), new BienDonadoDTO(6, null, 2L, null, false)));

        assertEquals(2, existente.getBienes().size());
        assertEquals("Una donación", existente.getDescripcion());
        verify(ctx.donacionRepository).save(existente);
    }

    @Test
    @DisplayName("Actualizar: donación ya segmentada -> DonacionYaSegmentadaException y no se guarda")
    void actualizarYaSegmentada() {
        Donacion existente = Fixtures.donacion(donante, new BienDonado(1, bienNormal, null));
        existente.marcarSegmentada();
        when(ctx.donacionRepository.findById(existente.getUuid())).thenReturn(Optional.of(existente));

        assertThrows(DonacionYaSegmentadaException.class,
                () -> ctx.gestor.actualizarDonacion(existente.getUuid(), request(new BienDonadoDTO(5, null, 1L, null, null))));

        verify(ctx.donacionRepository, never()).save(any(Donacion.class));
    }

    @Test
    @DisplayName("Actualizar: donación inexistente -> DonacionNotFoundException")
    void actualizarInexistente() {
        assertThrows(DonacionNotFoundException.class,
                () -> ctx.gestor.actualizarDonacion(UUID.randomUUID(), request(new BienDonadoDTO(5, null, 1L, null, null))));
    }

    @Test
    @DisplayName("Actualizar: si un bien nuevo no existe -> BienNotFoundException y la donación queda intacta")
    void actualizarBienInexistente() {
        Donacion existente = Fixtures.donacion(donante, new BienDonado(1, bienNormal, null));
        when(ctx.donacionRepository.findById(existente.getUuid())).thenReturn(Optional.of(existente));
        when(ctx.bienRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(BienNotFoundException.class,
                () -> ctx.gestor.actualizarDonacion(existente.getUuid(), request(new BienDonadoDTO(5, null, 77L, null, null))));

        assertEquals(1, existente.getBienes().size());
    }

    // ------------------------------------------------------------------ eliminar

    @Test
    @DisplayName("Eliminar: donación no segmentada se borra y se devuelve su DTO")
    void eliminarOk() {
        Donacion existente = Fixtures.donacion(donante, new BienDonado(1, bienNormal, null));
        when(ctx.donacionRepository.findById(existente.getUuid())).thenReturn(Optional.of(existente));

        DonacionResponseDTO borrada = ctx.gestor.eliminarDonacionByUUID(existente.getUuid());

        assertEquals(existente.getUuid(), borrada.getUuid());
        verify(ctx.donacionRepository).deleteById(existente.getUuid());
    }

    /**
     * [POSIBLE BUG]
     * DonacionResponseDTO tiene el campo fueSegmentada pero su constructor lo inicializa SIEMPRE en false
     * (y Mapper.toDTO(Donacion) no se lo pasa). Entonces yaFueSegmentada() es siempre false y el chequeo
     * "if (d.yaFueSegmentada()) throw new DonacionYaSegmentadaException()" nunca se cumple:
     * se puede borrar una donación que ya fue segmentada (y que ya tiene donaciones independientes colgando).
     */
    @Test
    @DisplayName("[POSIBLE BUG] Eliminar: donación ya segmentada debería dar DonacionYaSegmentadaException y no borrarse")
    void eliminarYaSegmentada() {
        Donacion existente = Fixtures.donacion(donante, new BienDonado(1, bienNormal, null));
        existente.marcarSegmentada();
        when(ctx.donacionRepository.findById(existente.getUuid())).thenReturn(Optional.of(existente));

        assertThrows(DonacionYaSegmentadaException.class, () -> ctx.gestor.eliminarDonacionByUUID(existente.getUuid()));

        verify(ctx.donacionRepository, never()).deleteById(any(UUID.class));
    }
}
