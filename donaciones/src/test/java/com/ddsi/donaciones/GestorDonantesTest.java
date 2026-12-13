package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ddsi.donaciones.service.GestorDirecciones;
import com.ddsi.donaciones.service.GestorDonantes;
import com.ddsi.donaciones.service.IncentivosService;
import com.ddsi.donaciones.service.NotificacionDispatcherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.dto.ContactoIncentivosDTO;
import com.ddsi.donaciones.dto.ContactoRequestDTO;
import com.ddsi.donaciones.dto.ContactoResponseDTO;
import com.ddsi.donaciones.dto.DonanteRequestDTO;
import com.ddsi.donaciones.dto.DonanteResponseDTO;
import com.ddsi.donaciones.dto.PersonaHumanaRequestPostDTO;
import com.ddsi.donaciones.errors.ContactoNotFoundException;
import com.ddsi.donaciones.errors.DonanteNotFoundException;
import com.ddsi.donaciones.errors.DonanteYaExistenteException;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.ContactoRepository;
import com.ddsi.donaciones.repository.DonanteRepository;

/**
 * Tests unitarios de GestorDonantes. Repositorios, mapper, notificaciones e incentivos están mockeados.
 */
@ExtendWith(MockitoExtension.class)
class GestorDonantesTest {

    @Mock private Mapper mapper;
    @Mock private DonanteRepository donanteRepository;
    @Mock private ContactoRepository contactoRepository;
    @Mock private NotificacionDispatcherService notificacionDispatcherService;
    @Mock private GestorDirecciones gestorDirecciones;
    @Mock private IncentivosService incentivosService;

    private GestorDonantes gestor;

    private UUID uuid;
    private PersonaHumana donante;

    @BeforeEach
    void setUp() {
        gestor = new GestorDonantes(mapper, donanteRepository, contactoRepository, notificacionDispatcherService,
                gestorDirecciones, incentivosService);
        uuid = UUID.randomUUID();
        Contacto mail = new Contacto("ana@mail.com", TipoContacto.MAIL);
        donante = new PersonaHumana("ana@mail.com", new Documento(TipoDocumento.DNI, "30111222"), "Ana Navarro", 30,
                Genero.OTRO, null, mail, new ArrayList<>(List.of(mail)));
        donante.setUuid(uuid);
    }

    // ================================================================ consultas

    @Test
    void obtenerDonante_inexistente_lanzaDonanteNotFound() {
        when(donanteRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(DonanteNotFoundException.class, () -> gestor.obtenerDonante(uuid));
    }

    @Test
    void getDonantes_devuelveSoloLosActivosMapeadosADTO() {
        DonanteResponseDTO dto = org.mockito.Mockito.mock(DonanteResponseDTO.class);
        when(donanteRepository.findByActivo(true)).thenReturn(List.of(donante));
        when(mapper.toDTO(any(Donante.class))).thenReturn(dto);

        assertEquals(List.of(dto), gestor.getDonantes());
    }

    // ================================================================ baja

    @Test
    void eliminarDonante_hacerBajaLogicaYAvisaAIncentivos() {
        when(donanteRepository.findById(uuid)).thenReturn(Optional.of(donante));
        when(donanteRepository.save(donante)).thenReturn(donante);
        DonanteResponseDTO dto = org.mockito.Mockito.mock(DonanteResponseDTO.class);
        when(mapper.toDTO(any(Donante.class))).thenReturn(dto);

        assertSame(dto, gestor.eliminarDonante(uuid));

        assertFalse(donante.getActivo());
        verify(incentivosService).eliminarDonante(uuid);
    }

    @Test
    void eliminarDonante_yaDadoDeBaja_lanzaDonanteNotFoundYNoAvisaAIncentivos() {
        donante.setActivo(false);
        when(donanteRepository.findById(uuid)).thenReturn(Optional.of(donante));

        assertThrows(DonanteNotFoundException.class, () -> gestor.eliminarDonante(uuid));

        verifyNoInteractions(incentivosService);
        verify(donanteRepository, never()).save(any());
    }

    // ================================================================ alta

    @Test
    void registrarDonante_siElMailYaExiste_lanzaDonanteYaExistenteYNoNotifica() {
        when(donanteRepository.existsByMailAndActivoTrue("ana@mail.com")).thenReturn(true);

        assertThrows(DonanteYaExistenteException.class,
                () -> gestor.registrarDonante(new DonanteRequestDTO("ana@mail.com", null, "Humana")));

        verifyNoInteractions(notificacionDispatcherService);
    }

    @Test
    void registrarDonante_conMailNuevo_envíaElMailDeBienvenida() {
        // registrarDonanteSinNotificar castea el DTO según el tipo, así que hay que pasarle el DTO de persona humana real
        PersonaHumanaRequestPostDTO dto = new PersonaHumanaRequestPostDTO("nuevo@mail.com",
                new Documento(TipoDocumento.DNI, "30111222"), "Nuevo Donante", 30, Genero.OTRO, null);
        UUID uuidNuevo = UUID.randomUUID();
        when(donanteRepository.existsByMailAndActivoTrue("nuevo@mail.com")).thenReturn(false);
        when(donanteRepository.save(any(Donante.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toDTO(any(Donante.class))).thenReturn(
                new DonanteResponseDTO(uuidNuevo, "nuevo@mail.com", List.of(), dto.getDocumento(), "Humana"));

        gestor.registrarDonante(dto);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Contacto>> contactos = ArgumentCaptor.forClass(List.class);
        verify(notificacionDispatcherService).notificar(contactos.capture(), anyString(), eq(uuidNuevo));
        assertEquals(1, contactos.getValue().size());
        assertEquals("nuevo@mail.com", contactos.getValue().get(0).getDireccion());
        assertEquals(TipoContacto.MAIL, contactos.getValue().get(0).getTipoContacto());
        verify(incentivosService).enviarDonante(any());
    }

    @Test
    void registrarDonanteSinNotificar_siElMailYaExiste_lanzaDonanteYaExistente() {
        when(donanteRepository.existsByMailAndActivoTrue("ana@mail.com")).thenReturn(true);

        assertThrows(DonanteYaExistenteException.class,
                () -> gestor.registrarDonanteSinNotificar(new DonanteRequestDTO("ana@mail.com", null, "Humana")));

        verify(donanteRepository, never()).save(any());
    }

    @Test
    void registrarDonanteSinNotificar_conTipoDeDonanteDesconocido_lanzaUnprocessableEntity() {
        when(donanteRepository.existsByMailAndActivoTrue("x@mail.com")).thenReturn(false);

        assertThrows(UnprocessableEntityException.class,
                () -> gestor.registrarDonanteSinNotificar(new DonanteRequestDTO("x@mail.com", new Documento(TipoDocumento.DNI, "30111222"), "Marciano")));

        verify(donanteRepository, never()).save(any());
        verifyNoInteractions(incentivosService);
    }

    @Test
    void registrarDonanteSinNotificar_sinDocumento_lanzaUnprocessableEntity() {
        assertThrows(UnprocessableEntityException.class,
                () -> gestor.registrarDonanteSinNotificar(new DonanteRequestDTO("x@mail.com", null, "Humana")));

        verify(donanteRepository, never()).save(any());
        verifyNoInteractions(incentivosService);
    }

    // ================================================================ contactos

    @Test
    void agregarContactoADonante_guardaElContactoLoSumaAlDonanteYAvisaAIncentivos() {
        Contacto guardado = new Contacto("1155550000", TipoContacto.SMS);
        guardado.setId(7L);
        when(donanteRepository.findById(uuid)).thenReturn(Optional.of(donante));
        when(contactoRepository.save(any(Contacto.class))).thenReturn(guardado);
        ContactoResponseDTO dto = org.mockito.Mockito.mock(ContactoResponseDTO.class);
        when(mapper.toDTO(guardado)).thenReturn(dto);

        ContactoResponseDTO resultado = gestor.agregarContactoADonante(uuid, new ContactoRequestDTO("1155550000", TipoContacto.SMS));

        assertSame(dto, resultado);
        assertTrue(donante.getMediosDeContacto().contains(guardado));
        ArgumentCaptor<ContactoIncentivosDTO> enviado = ArgumentCaptor.forClass(ContactoIncentivosDTO.class);
        verify(incentivosService).enviarContacto(eq(uuid), enviado.capture());
        assertEquals(7L, enviado.getValue().getId());
    }

    @Test
    void agregarContactoADonante_aUnDonanteDadoDeBaja_lanzaDonanteNotFound() {
        donante.setActivo(false);
        when(donanteRepository.findById(uuid)).thenReturn(Optional.of(donante));

        assertThrows(DonanteNotFoundException.class,
                () -> gestor.agregarContactoADonante(uuid, new ContactoRequestDTO("1155550000", TipoContacto.SMS)));

        verifyNoInteractions(incentivosService);
        verify(contactoRepository, never()).save(any());
    }

    @Test
    void eliminarContacto_inexistente_lanzaContactoNotFound() {
        when(contactoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ContactoNotFoundException.class, () -> gestor.eliminarContacto(uuid, 9L));

        verify(contactoRepository, never()).deleteById(any());
    }

    @Test
    void eliminarContacto_loBorraYAvisaAIncentivos() {
        Contacto sms = new Contacto("1155550000", TipoContacto.SMS);
        sms.setId(7L);
        donante.agregarContacto(sms);
        when(contactoRepository.findById(7L)).thenReturn(Optional.of(sms));
        when(donanteRepository.findById(uuid)).thenReturn(Optional.of(donante));
        when(mapper.toDTO(sms)).thenReturn(org.mockito.Mockito.mock(ContactoResponseDTO.class));

        gestor.eliminarContacto(uuid, 7L);

        verify(contactoRepository).deleteById(7L);
        verify(incentivosService).eliminarContacto(7L);
        assertFalse(donante.getMediosDeContacto().contains(sms));
    }

    // ================================================================ scheduler

    @Test
    void notificarDonantesInactivos_avisaALosQueNoDonanDesdeHaceMasDe20Dias() {
        when(donanteRepository.buscarDonantesQueNoDonanDesde(LocalDate.now().minusDays(20))).thenReturn(List.of(donante));

        gestor.notificarDonantesInactivos();

        verify(notificacionDispatcherService).notificar(eq(donante.getMediosDeContacto()), anyString(), eq(uuid));
    }

    @Test
    void notificarDonantesInactivos_sinDonantesInactivos_noNotificaANadie() {
        when(donanteRepository.buscarDonantesQueNoDonanDesde(any(LocalDate.class))).thenReturn(List.of());

        gestor.notificarDonantesInactivos();

        verify(notificacionDispatcherService, never()).notificar(anyList(), anyString(), any());
    }
}