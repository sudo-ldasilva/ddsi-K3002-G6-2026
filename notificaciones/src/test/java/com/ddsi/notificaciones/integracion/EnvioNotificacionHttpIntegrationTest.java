package com.ddsi.notificaciones.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.lang.reflect.Constructor;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.ddsi.notificaciones.controller.NotificacionController;
import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;
import com.ddsi.notificaciones.repository.NotificacionesRepository;
import com.ddsi.notificaciones.service.GestorNotificaciones;
import com.ddsi.notificaciones.service.NotificacionService;

/**
 * CASO DE USO: "Otro microservicio (Donaciones) pide enviar una notificación: POST /notificaciones"
 *
 * Integran (REALES): NotificacionController -> NotificacionService -> GestorNotificaciones -> dominio, con el
 * JSON deserializándose de verdad. Mock: el repositorio de Mongo.
 */
class EnvioNotificacionHttpIntegrationTest {

    private NotificacionesRepository repository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        repository = mock(NotificacionesRepository.class);
        Constructor<GestorNotificaciones> ctor =
                GestorNotificaciones.class.getDeclaredConstructor(List.class, NotificacionesRepository.class);
        ctor.setAccessible(true);
        GestorNotificaciones gestor = ctor.newInstance(List.of(), repository);

        NotificacionController controller = new NotificacionController();
        ReflectionTestUtils.setField(controller, "notificacionService", new NotificacionService(gestor));
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private int enviar(String json) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/notificaciones")
                .contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
        return resultado.getResponse().getStatus();
    }

    @Test
    @DisplayName("Request válido: 200 y se persiste una notificación PENDIENTE")
    void requestValido() throws Exception {
        int status = enviar("{\"contactos\":[{\"tipoContacto\":\"MAIL\",\"direccion\":\"a@b.com\"}],\"mensaje\":\"Hola\"}");

        assertEquals(200, status);
        ArgumentCaptor<Notificacion> guardada = ArgumentCaptor.forClass(Notificacion.class);
        verify(repository).save(guardada.capture());
        assertEquals("Hola", guardada.getValue().getMensaje());
        assertEquals(TipoContacto.MAIL,
                guardada.getValue().getSiguienteContactoAIntentar().getContacto().getTipoContacto());
    }

    @Test
    @DisplayName("Request con varios contactos (TELEFONO + MAIL): se persiste UNA sola notificación")
    void variosContactos() throws Exception {
        int status = enviar("{\"contactos\":[{\"tipoContacto\":\"TELEFONO\",\"direccion\":\"1155550000\"},"
                + "{\"tipoContacto\":\"MAIL\",\"direccion\":\"a@b.com\"}],\"mensaje\":\"Hola\"}");

        assertEquals(200, status);
        verify(repository).save(any(Notificacion.class));
    }

    /**
     * [POSIBLE BUG] NotificacionService tiene un método validar(request) que chequea contactos nulos, tipo nulo,
     * dirección vacía y mensaje vacío, pero NADIE lo llama (ni el controller ni enviar()). Los tres tests que siguen
     * esperan un 400 y que no se persista nada; con el código actual lo más probable es que fallen (500 por
     * NullPointerException o 200 guardando basura).
     */
    @Test
    @DisplayName("[POSIBLE BUG] Request sin 'contactos' debería dar 400")
    void sinContactos() throws Exception {
        assertEquals(400, enviar("{\"mensaje\":\"Hola\"}"));
        verify(repository, never()).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("[POSIBLE BUG] Request con mensaje vacío debería dar 400")
    void mensajeVacio() throws Exception {
        assertEquals(400, enviar("{\"contactos\":[{\"tipoContacto\":\"SMS\",\"direccion\":\"1155550000\"}],\"mensaje\":\"\"}"));
        verify(repository, never()).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("[POSIBLE BUG] Request con una dirección de contacto en blanco debería dar 400")
    void direccionEnBlanco() throws Exception {
        assertEquals(400, enviar("{\"contactos\":[{\"tipoContacto\":\"SMS\",\"direccion\":\"  \"}],\"mensaje\":\"Hola\"}"));
        verify(repository, never()).save(any(Notificacion.class));
    }
}
