package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.dto.ContactoIncentivosDTO;
import com.ddsi.donaciones.dto.ContactoRequestDTO;
import com.ddsi.donaciones.dto.DireccionRequestDTO;
import com.ddsi.donaciones.dto.DonanteIncentivosDTO;
import com.ddsi.donaciones.dto.DonanteResponseDTO;
import com.ddsi.donaciones.dto.PersonaHumanaRequestPostDTO;
import com.ddsi.donaciones.dto.PersonaHumanaRequestPutDTO;
import com.ddsi.donaciones.errors.CiudadNotFoundException;
import com.ddsi.donaciones.errors.ContactoNotFoundException;
import com.ddsi.donaciones.errors.DonanteNoEsPersonaHumanaException;
import com.ddsi.donaciones.errors.DonanteNotFoundException;
import com.ddsi.donaciones.errors.DonanteYaExistenteException;
import com.ddsi.donaciones.errors.ErrorConexionConIncentivosException;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.ContactoRepository;
import com.ddsi.donaciones.repository.DonanteRepository;
import com.ddsi.donaciones.service.GestorDirecciones;
import com.ddsi.donaciones.service.GestorDonantes;
import com.ddsi.donaciones.service.IncentivosService;
import com.ddsi.donaciones.service.NotificacionDispatcherService;

/**
 * CASO DE USO: "Alta, modificación y baja de donantes (y sus contactos)"
 *
 * Alta: valida mail duplicado y tipo de persona, guarda y sincroniza el donante y sus contactos con Incentivos.
 * Baja lógica: pasa a inactivo y avisa a Incentivos. Modificación: valida tipo de persona, estado y contacto.
 *
 * Integran (REALES): GestorDonantes + dominio + Mapper.
 * Mocks: repositorios, GestorDirecciones, IncentivosService y NotificacionDispatcherService.
 */
class GestionDonantesIntegrationTest {

    private DonanteRepository donanteRepository;
    private ContactoRepository contactoRepository;
    private GestorDirecciones gestorDirecciones;
    private IncentivosService incentivosService;
    private NotificacionDispatcherService dispatcher;
    private GestorDonantes gestor;

    private final DireccionRequestDTO direccionRequest = new DireccionRequestDTO("Calle Falsa", null, null, "123", null, 1L);

    @BeforeEach
    void setUp() {
        donanteRepository = mock(DonanteRepository.class);
        contactoRepository = mock(ContactoRepository.class);
        gestorDirecciones = mock(GestorDirecciones.class);
        incentivosService = mock(IncentivosService.class);
        dispatcher = mock(NotificacionDispatcherService.class);
        gestor = new GestorDonantes(new Mapper(), donanteRepository, contactoRepository, dispatcher,
                gestorDirecciones, incentivosService);

        when(gestorDirecciones.registrarDireccion(any(DireccionRequestDTO.class)))
                .thenReturn(Fixtures.direccion("Calle Falsa", "123"));

        // "BD": al guardar se le asignan ids a donante y contactos, como haría JPA
        when(donanteRepository.save(any(Donante.class))).thenAnswer(inv -> {
            Donante donante = inv.getArgument(0);
            if (donante.getId() == null) {
                donante.setUuid(UUID.randomUUID());
            }
            long id = 1;
            for (Contacto contacto : donante.getMediosDeContacto()) {
                if (contacto.getId() == null) {
                    contacto.setId(id++);
                }
            }
            return donante;
        });
    }

    private PersonaHumanaRequestPostDTO humano(String mail) {
        return new PersonaHumanaRequestPostDTO(mail, new Documento(TipoDocumento.DNI, "30111222"),
                "Ana Gomez", 30, Genero.FEMENINO, direccionRequest);
    }

    private PersonaHumanaRequestPutDTO cambios(Long medioPredeterminado) {
        return new PersonaHumanaRequestPutDTO("nuevo@mail.com", new Documento(TipoDocumento.DNI, "30999888"),
                "Ana Perez", 31, Genero.FEMENINO, direccionRequest, medioPredeterminado);
    }

    // ================================================================== alta

    @Test
    @DisplayName("Alta de persona humana: se guarda activa y se sincronizan donante y contactos con Incentivos")
    void altaHumanaOk() {
        DonanteResponseDTO respuesta = gestor.registrarDonanteSinNotificar(humano("nuevo@mail.com"));

        ArgumentCaptor<Donante> guardado = ArgumentCaptor.forClass(Donante.class);
        verify(donanteRepository).save(guardado.capture());
        assertInstanceOf(PersonaHumana.class, guardado.getValue());
        assertEquals("nuevo@mail.com", guardado.getValue().getMail());
        assertTrue(guardado.getValue().getActivo());
        assertNotNull(respuesta);

        ArgumentCaptor<DonanteIncentivosDTO> aIncentivos = ArgumentCaptor.forClass(DonanteIncentivosDTO.class);
        verify(incentivosService).enviarDonante(aIncentivos.capture());
        assertEquals(guardado.getValue().getId(), aIncentivos.getValue().getUuid());

        ArgumentCaptor<ContactoIncentivosDTO> contacto = ArgumentCaptor.forClass(ContactoIncentivosDTO.class);
        verify(incentivosService).enviarContacto(eq(guardado.getValue().getId()), contacto.capture());
        assertEquals("nuevo@mail.com", contacto.getValue().getDireccion());
    }

    @Test
    @DisplayName("Alta: mail ya registrado por un donante activo -> DonanteYaExistenteException, no se guarda ni se avisa")
    void altaMailDuplicado() {
        when(donanteRepository.existsByMailAndActivoTrue("ya@mail.com")).thenReturn(true);

        assertThrows(DonanteYaExistenteException.class,
                () -> gestor.registrarDonanteSinNotificar(humano("ya@mail.com")));

        verify(donanteRepository, never()).save(any(Donante.class));
        verifyNoInteractions(incentivosService);
    }


    @Test
    @DisplayName("Alta: si la ciudad de la dirección no existe el error se propaga y no se guarda")
    void altaCiudadInexistente() {
        when(gestorDirecciones.registrarDireccion(any(DireccionRequestDTO.class))).thenThrow(new CiudadNotFoundException());

        assertThrows(CiudadNotFoundException.class,
                () -> gestor.registrarDonanteSinNotificar(humano("nuevo@mail.com")));

        verify(donanteRepository, never()).save(any(Donante.class));
    }

    @Test
    @DisplayName("Alta: si Incentivos está caído -> ErrorConexionConIncentivosException y no se sincronizan los contactos")
    void altaIncentivosCaido() {
        doThrow(new ErrorConexionConIncentivosException()).when(incentivosService).enviarDonante(any());

        assertThrows(ErrorConexionConIncentivosException.class,
                () -> gestor.registrarDonanteSinNotificar(humano("nuevo@mail.com")));

        verify(incentivosService, never()).enviarContacto(any(UUID.class), any(ContactoIncentivosDTO.class));
    }

    // ================================================================== baja

    @Test
    @DisplayName("Baja: el donante pasa a inactivo y se avisa a Incentivos")
    void bajaOk() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        when(donanteRepository.findById(donante.getId())).thenReturn(Optional.of(donante));

        gestor.eliminarDonante(donante.getId());

        assertFalse(donante.getActivo());
        verify(donanteRepository).save(donante);
        verify(incentivosService).eliminarDonante(donante.getId());
    }

    @Test
    @DisplayName("Baja: donante inexistente -> DonanteNotFoundException")
    void bajaInexistente() {
        assertThrows(DonanteNotFoundException.class, () -> gestor.eliminarDonante(UUID.randomUUID()));

        verifyNoInteractions(incentivosService);
    }

    @Test
    @DisplayName("Baja: donante que ya estaba dado de baja -> DonanteNotFoundException y no se avisa a Incentivos")
    void bajaYaInactivo() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        donante.setActivo(false);
        when(donanteRepository.findById(donante.getId())).thenReturn(Optional.of(donante));

        assertThrows(DonanteNotFoundException.class, () -> gestor.eliminarDonante(donante.getId()));

        verifyNoInteractions(incentivosService);
    }

    // ================================================================== modificación

    @Test
    @DisplayName("Modificar humano: actualiza los datos y el medio de contacto predeterminado")
    void modificarHumanoOk() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        donante.getMediosDeContacto().get(0).setId(5L);            // ids chicos: el bug de abajo no se ve
        when(donanteRepository.findById(donante.getId())).thenReturn(Optional.of(donante));

        gestor.actualizarPersonaHumana(donante.getId(), cambios(5L));

        assertEquals("nuevo@mail.com", donante.getMail());
        assertEquals("Ana Perez", donante.getNombreYApellido());
        verify(donanteRepository).save(donante);
    }

    /**
     * [POSIBLE BUG] En actualizarPersonaHumana se busca el medio predeterminado con
     *     filter(d -> d.getId() == dto.getMedioPredeterminado())
     * y las dos cosas son java.lang.Long (objetos), no long. "==" compara referencias: solo da true para valores
     * entre -128 y 127 (cache de Long). Con ids reales de la base (más grandes) siempre da false y se lanza
     * ContactoNotFoundException aunque el contacto exista y pertenezca al donante.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Modificar humano: medio predeterminado con id grande (>127) debería encontrarse")
    void modificarHumanoConIdDeContactoGrande() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        donante.getMediosDeContacto().get(0).setId(1000L);
        when(donanteRepository.findById(donante.getId())).thenReturn(Optional.of(donante));

        gestor.actualizarPersonaHumana(donante.getId(), cambios(1000L));

        verify(donanteRepository).save(donante);
    }

    @Test
    @DisplayName("Modificar humano: el medio predeterminado no pertenece al donante -> ContactoNotFoundException")
    void modificarHumanoMedioInexistente() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        donante.getMediosDeContacto().get(0).setId(5L);
        when(donanteRepository.findById(donante.getId())).thenReturn(Optional.of(donante));

        assertThrows(ContactoNotFoundException.class, () -> gestor.actualizarPersonaHumana(donante.getId(), cambios(6L)));

        verify(donanteRepository, never()).save(any(Donante.class));
    }

    @Test
    @DisplayName("Modificar humano: si el donante es una persona jurídica -> DonanteNoEsPersonaHumanaException")
    void modificarHumanoPeroEsJuridica() {
        UUID uuid = UUID.randomUUID();
        PersonaJuridica juridica = mock(PersonaJuridica.class);
        when(juridica.getActivo()).thenReturn(true);
        when(donanteRepository.findById(uuid)).thenReturn(Optional.of(juridica));

        assertThrows(DonanteNoEsPersonaHumanaException.class, () -> gestor.actualizarPersonaHumana(uuid, cambios(5L)));
    }

    @Test
    @DisplayName("Modificar humano: donante dado de baja o inexistente -> DonanteNotFoundException")
    void modificarHumanoInactivoOInexistente() {
        PersonaHumana inactivo = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        inactivo.setActivo(false);
        when(donanteRepository.findById(inactivo.getId())).thenReturn(Optional.of(inactivo));

        assertThrows(DonanteNotFoundException.class, () -> gestor.actualizarPersonaHumana(inactivo.getId(), cambios(5L)));
        assertThrows(DonanteNotFoundException.class, () -> gestor.actualizarPersonaHumana(UUID.randomUUID(), cambios(5L)));
    }

    // ================================================================== contactos

    @Test
    @DisplayName("Agregar contacto: se guarda, se agrega al donante y se informa a Incentivos")
    void agregarContactoOk() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        when(donanteRepository.findById(donante.getId())).thenReturn(Optional.of(donante));
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> {
            Contacto contacto = inv.getArgument(0);
            contacto.setId(77L);
            return contacto;
        });

        gestor.agregarContactoADonante(donante.getId(), new ContactoRequestDTO("1155556666", TipoContacto.WHATSAPP));

        assertTrue(donante.tieneContacto(new Contacto("1155556666", TipoContacto.WHATSAPP)));
        verify(incentivosService).enviarContacto(eq(donante.getId()), any(ContactoIncentivosDTO.class));
    }

    @Test
    @DisplayName("Agregar contacto: donante inexistente o dado de baja -> DonanteNotFoundException y no se guarda el contacto")
    void agregarContactoDonanteInvalido() {
        PersonaHumana inactivo = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        inactivo.setActivo(false);
        when(donanteRepository.findById(inactivo.getId())).thenReturn(Optional.of(inactivo));

        assertThrows(DonanteNotFoundException.class,
                () -> gestor.agregarContactoADonante(inactivo.getId(), new ContactoRequestDTO("1155556666", TipoContacto.SMS)));
        assertThrows(DonanteNotFoundException.class,
                () -> gestor.agregarContactoADonante(UUID.randomUUID(), new ContactoRequestDTO("1155556666", TipoContacto.SMS)));

        verify(contactoRepository, never()).save(any(Contacto.class));
    }

    @Test
    @DisplayName("Eliminar contacto: se borra, se quita del donante y se informa a Incentivos")
    void eliminarContactoOk() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        Contacto whatsapp = new Contacto("1155556666", TipoContacto.WHATSAPP);
        whatsapp.setId(8L);
        donante.agregarContacto(whatsapp);
        when(donanteRepository.findById(donante.getId())).thenReturn(Optional.of(donante));
        when(contactoRepository.findById(8L)).thenReturn(Optional.of(whatsapp));

        gestor.eliminarContacto(donante.getId(), 8L);

        assertFalse(donante.tieneContacto(whatsapp));
        verify(contactoRepository).deleteById(8L);
        verify(incentivosService).eliminarContacto(8L);
    }

    @Test
    @DisplayName("Eliminar contacto: el contacto no existe -> ContactoNotFoundException")
    void eliminarContactoInexistente() {
        assertThrows(ContactoNotFoundException.class, () -> gestor.eliminarContacto(UUID.randomUUID(), 404L));

        verify(contactoRepository, never()).deleteById(any(Long.class));
    }

    /**
     * [POSIBLE BUG - seguridad/integridad]
     * DELETE /donantes/{uuid}/contactos/{id}: eliminarContacto busca el contacto por id y lo BORRA de la base y de
     * Incentivos antes de verificar que pertenezca al donante de la URL. Después hace donante.eliminarContacto(c),
     * que si no lo tiene simplemente no hace nada. Resultado: se puede borrar el contacto de OTRO donante.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Eliminar contacto de otro donante debería dar ContactoNotFoundException y NO borrarlo")
    void eliminarContactoAjeno() {
        PersonaHumana yo = Fixtures.donante(UUID.randomUUID(), "yo@mail.com");
        Contacto contactoDeOtro = new Contacto("otro@mail.com", TipoContacto.MAIL);
        contactoDeOtro.setId(9L);
        when(donanteRepository.findById(yo.getId())).thenReturn(Optional.of(yo));
        when(contactoRepository.findById(9L)).thenReturn(Optional.of(contactoDeOtro));

        assertThrows(ContactoNotFoundException.class, () -> gestor.eliminarContacto(yo.getId(), 9L));

        verify(contactoRepository, never()).deleteById(any(Long.class));
        verify(incentivosService, never()).eliminarContacto(any(Long.class));
    }
}
