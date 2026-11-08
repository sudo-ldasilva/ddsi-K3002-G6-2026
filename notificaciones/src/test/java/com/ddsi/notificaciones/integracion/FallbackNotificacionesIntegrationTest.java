package com.ddsi.notificaciones.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import com.ddsi.notificaciones.domain.Contacto;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;
import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;
import com.ddsi.notificaciones.errors.NoMasContactosException;
import com.ddsi.notificaciones.repository.NotificacionesRepository;
import com.ddsi.notificaciones.service.EnvioEmailAdapter;
import com.ddsi.notificaciones.service.EnvioSMSAdapter;
import com.ddsi.notificaciones.service.EnvioWhatsAppAdapter;
import com.ddsi.notificaciones.service.GestorNotificaciones;
import com.ddsi.notificaciones.service.NotificadorEmail;
import com.ddsi.notificaciones.service.NotificadorSMS;
import com.ddsi.notificaciones.service.NotificadorStrategy;
import com.ddsi.notificaciones.service.NotificadorWsp;

/**
 * CASO DE USO: "Enviar una notificación con fallback entre medios de contacto"
 *
 * Un contacto TELEFONO se expande en SMS + WhatsApp. El cron (cada minuto) procesa UN medio por notificación por
 * vuelta: PENDIENTE -> intenta enviar; ENVIADA -> consulta si fue recibida. Si un medio falla o no se recibe,
 * en la vuelta siguiente se prueba el próximo. Si todos fallan la notificación queda FALLIDA.
 *
 * Integran (REALES): GestorNotificaciones + NotificadorSMS/Wsp/Email + dominio Notificacion.
 * Mocks: los adapters de proveedores externos (Twilio, Infobip, JavaMail...) y el repositorio de Mongo, que se
 * simula en memoria para poder correr varias "vueltas" del cron.
 */
class FallbackNotificacionesIntegrationTest {

    private static final String TEL = "1155550000";

    private EnvioSMSAdapter sms;
    private EnvioWhatsAppAdapter wsp;
    private EnvioEmailAdapter mail;
    private NotificacionesRepository repository;
    private final List<Notificacion> bd = new ArrayList<>();
    private GestorNotificaciones gestor;

    @BeforeEach
    void setUp() throws Exception {
        sms = mock(EnvioSMSAdapter.class);
        wsp = mock(EnvioWhatsAppAdapter.class);
        mail = mock(EnvioEmailAdapter.class);
        repository = mock(NotificacionesRepository.class);

        // Mongo en memoria: devuelve lo que no está en proceso y no está en los estados excluidos
        when(repository.findByEnProcesoFalseAndEstadoNotIn(anyCollection())).thenAnswer(inv -> {
            Collection<EstadoNotificacion> excluidos = inv.getArgument(0);
            return bd.stream()
                    .filter(n -> !n.getEnProceso() && !excluidos.contains(n.getEstado()))
                    .collect(Collectors.toCollection(ArrayList::new));
        });
        when(repository.save(any(Notificacion.class))).thenAnswer(inv -> {
            Notificacion n = inv.getArgument(0);
            bd.add(n);
            return n;
        });

        gestor = crearGestor(List.of(new NotificadorSMS(sms), new NotificadorWsp(wsp), new NotificadorEmail(mail)));
    }

    /** El constructor de GestorNotificaciones es privado (Spring lo usa por reflexión); hacemos lo mismo. */
    private GestorNotificaciones crearGestor(List<NotificadorStrategy> strategies) throws Exception {
        Constructor<GestorNotificaciones> ctor =
                GestorNotificaciones.class.getDeclaredConstructor(List.class, NotificacionesRepository.class);
        ctor.setAccessible(true);
        return ctor.newInstance(strategies, repository);
    }

    /** Notificación a un teléfono, con referencias a sus dos contactos para poder inspeccionarlos. */
    private record NotifTelefono(Notificacion notificacion, ContactoDeNotificacion sms, ContactoDeNotificacion wsp) { }

    private NotifTelefono notificacionATelefono() {
        ArrayList<ContactoDeNotificacion> contactos = gestor.crearContactosNotificacion(new Contacto(TipoContacto.TELEFONO, TEL));
        Notificacion n = new Notificacion("Hola", contactos);
        bd.add(n);
        return new NotifTelefono(n, contactos.get(0), contactos.get(1));
    }

    // ------------------------------------------------------------------ creación

    @Test
    @DisplayName("Crear: un contacto TELEFONO se expande en SMS y después WhatsApp (ese orden de intento)")
    void telefonoSeExpande() {
        gestor.crearNotificacion(new ArrayList<>(List.of(new Contacto(TipoContacto.TELEFONO, TEL))), "Hola");

        ArgumentCaptor<Notificacion> guardada = ArgumentCaptor.forClass(Notificacion.class);
        verify(repository).save(guardada.capture());
        Notificacion n = guardada.getValue();
        assertEquals(EstadoNotificacion.PENDIENTE, n.getEstado());

        ContactoDeNotificacion primero = n.getSiguienteContactoAIntentar();
        assertEquals(TipoContacto.SMS, primero.getContacto().getTipoContacto());
        primero.setEstado(EstadoNotificacion.FALLIDA);
        assertEquals(TipoContacto.WHATSAPP, n.getSiguienteContactoAIntentar().getContacto().getTipoContacto());
    }

    @Test
    @DisplayName("Crear: un contacto MAIL (u otro) no se expande: es un único intento")
    void mailNoSeExpande() {
        gestor.crearNotificacion(new ArrayList<>(List.of(new Contacto(TipoContacto.MAIL, "a@b.com"))), "Hola");

        ArgumentCaptor<Notificacion> guardada = ArgumentCaptor.forClass(Notificacion.class);
        verify(repository).save(guardada.capture());
        Notificacion n = guardada.getValue();
        n.getSiguienteContactoAIntentar().setEstado(EstadoNotificacion.FALLIDA);

        assertThrows(NoMasContactosException.class, n::getSiguienteContactoAIntentar);
    }

    // ------------------------------------------------------------------ fallback

    @Test
    @DisplayName("Camino feliz: SMS enviado -> confirmado RECIBIDA; WhatsApp nunca se usa y ya no se vuelve a procesar")
    void smsRecibido() {
        when(sms.enviarSMS(eq(TEL), anyString())).thenReturn("sms-1");
        when(sms.confirmarRecepcion(any(ContactoDeNotificacion.class))).thenReturn(EstadoNotificacion.RECIBIDA);
        NotifTelefono t = notificacionATelefono();

        gestor.procesarNotificaciones();                       // vuelta 1: envía
        assertEquals(EstadoNotificacion.ENVIADA, t.notificacion().getEstado());
        assertFalse(t.notificacion().getEnProceso(), "Al terminar la vuelta no debe quedar 'en proceso'");

        gestor.procesarNotificaciones();                       // vuelta 2: confirma
        assertEquals(EstadoNotificacion.RECIBIDA, t.notificacion().getEstado());

        gestor.procesarNotificaciones();                       // vuelta 3: no hay nada para hacer
        verify(sms, times(1)).enviarSMS(anyString(), anyString());
        verify(sms, times(1)).confirmarRecepcion(any(ContactoDeNotificacion.class));
        verify(wsp, never()).enviarWsp(anyString(), anyString());
    }

    @Test
    @DisplayName("Fallback: si el SMS no se puede enviar, la vuelta siguiente se prueba WhatsApp")
    void smsFallaEnvioSePruebaWhatsApp() {
        when(sms.enviarSMS(anyString(), anyString())).thenThrow(new RuntimeException("sin saldo"));
        when(wsp.enviarWsp(eq(TEL), anyString())).thenReturn("wsp-1");
        when(wsp.confirmarRecepcion(any(ContactoDeNotificacion.class))).thenReturn(EstadoNotificacion.RECIBIDA);
        NotifTelefono t = notificacionATelefono();

        gestor.procesarNotificaciones();
        assertEquals(EstadoNotificacion.FALLIDA, t.sms().getEstado());
        assertEquals(EstadoNotificacion.PENDIENTE, t.notificacion().getEstado(), "Todavía queda WhatsApp por probar");

        gestor.procesarNotificaciones();
        assertEquals(EstadoNotificacion.ENVIADA, t.wsp().getEstado());

        gestor.procesarNotificaciones();
        assertEquals(EstadoNotificacion.RECIBIDA, t.notificacion().getEstado());

        InOrder orden = inOrder(sms, wsp);
        orden.verify(sms).enviarSMS(eq(TEL), anyString());
        orden.verify(wsp).enviarWsp(eq(TEL), anyString());
    }

    @Test
    @DisplayName("Fallback: SMS enviado pero nunca recibido (confirmación FALLIDA) -> se prueba WhatsApp")
    void smsEnviadoPeroNoRecibido() {
        when(sms.enviarSMS(eq(TEL), anyString())).thenReturn("sms-1");
        when(sms.confirmarRecepcion(any(ContactoDeNotificacion.class))).thenReturn(EstadoNotificacion.FALLIDA);
        when(wsp.enviarWsp(eq(TEL), anyString())).thenReturn("wsp-1");
        when(wsp.confirmarRecepcion(any(ContactoDeNotificacion.class))).thenReturn(EstadoNotificacion.RECIBIDA);
        NotifTelefono t = notificacionATelefono();

        gestor.procesarNotificaciones();   // SMS enviado
        gestor.procesarNotificaciones();   // SMS no recibido
        assertEquals(EstadoNotificacion.FALLIDA, t.sms().getEstado());
        assertEquals(EstadoNotificacion.PENDIENTE, t.notificacion().getEstado());

        gestor.procesarNotificaciones();   // WhatsApp enviado
        gestor.procesarNotificaciones();   // WhatsApp recibido
        assertEquals(EstadoNotificacion.RECIBIDA, t.notificacion().getEstado());
    }

    @Test
    @DisplayName("Si SMS y WhatsApp fallan la notificación queda FALLIDA y no se reintenta")
    void todosLosMediosFallan() {
        when(sms.enviarSMS(anyString(), anyString())).thenThrow(new RuntimeException("sin saldo"));
        when(wsp.enviarWsp(anyString(), anyString())).thenThrow(new RuntimeException("sin sesión"));
        NotifTelefono t = notificacionATelefono();

        gestor.procesarNotificaciones();
        gestor.procesarNotificaciones();
        assertEquals(EstadoNotificacion.FALLIDA, t.notificacion().getEstado());

        gestor.procesarNotificaciones();   // no debería volver a intentar
        verify(sms, times(1)).enviarSMS(anyString(), anyString());
        verify(wsp, times(1)).enviarWsp(anyString(), anyString());
    }

    @Test
    @DisplayName("Un mail que falla deja la notificación FALLIDA directamente (no hay otro medio)")
    void mailFalla() {
        when(mail.enviarMail(anyString(), anyString())).thenThrow(new RuntimeException("SMTP caído"));
        ArrayList<ContactoDeNotificacion> contactos = new ArrayList<>(
                List.of(new ContactoDeNotificacion(new Contacto(TipoContacto.MAIL, "a@b.com"))));
        Notificacion n = new Notificacion("Hola", contactos);
        bd.add(n);

        gestor.procesarNotificaciones();

        assertEquals(EstadoNotificacion.FALLIDA, n.getEstado());
    }

    // ------------------------------------------------------------------ errores en el lote

    /**
     * [POSIBLE BUG GRAVE]
     * procesarNotificaciones() marca TODAS las notificaciones como enProceso=true y las guarda, y recién al final
     * del lote las "libera". Si procesarNotificacion(...) lanza una excepción (acá: un medio sin strategy
     * registrada; también pasa con NoMasContactosException o si un adapter lanza en confirmarRecepcion), el for se
     * corta y nunca se llega a liberar: esas notificaciones quedan enProceso=true PARA SIEMPRE y el cron ya no las
     * levanta (findByEnProcesoFalse...). Una sola notificación "venenosa" traba a las demás de su lote.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Si una notificación del lote falla, ninguna debería quedar 'en proceso' para siempre")
    void loteConFalloNoDejaNotificacionesColgadas() throws Exception {
        gestor = crearGestor(List.of(new NotificadorSMS(sms)));          // no hay strategy para WhatsApp
        Notificacion sinStrategy = new Notificacion("m1", new ArrayList<>(
                List.of(new ContactoDeNotificacion(new Contacto(TipoContacto.WHATSAPP, "1160")))));
        Notificacion valida = new Notificacion("m2", new ArrayList<>(
                List.of(new ContactoDeNotificacion(new Contacto(TipoContacto.SMS, TEL)))));
        bd.add(sinStrategy);
        bd.add(valida);
        when(sms.enviarSMS(eq(TEL), anyString())).thenReturn("sms-1");

        try {
            gestor.procesarNotificaciones();
        } catch (RuntimeException tolerada) {
            // Se tolera que propague el error; lo que no se tolera es dejar el estado inconsistente
        }

        assertFalse(sinStrategy.getEnProceso(), "La notificación que falló quedó enProceso=true: nunca se reintentará");
        assertFalse(valida.getEnProceso(), "La notificación válida quedó enProceso=true: nunca se enviará");
    }

    @Test
    @DisplayName("[POSIBLE BUG] Si una notificación del lote falla, las demás igualmente deberían enviarse")
    void loteConFalloIgualEnviaLasValidas() throws Exception {
        gestor = crearGestor(List.of(new NotificadorSMS(sms)));
        Notificacion sinStrategy = new Notificacion("m1", new ArrayList<>(
                List.of(new ContactoDeNotificacion(new Contacto(TipoContacto.WHATSAPP, "1160")))));
        Notificacion valida = new Notificacion("m2", new ArrayList<>(
                List.of(new ContactoDeNotificacion(new Contacto(TipoContacto.SMS, TEL)))));
        bd.add(sinStrategy);
        bd.add(valida);
        when(sms.enviarSMS(eq(TEL), anyString())).thenReturn("sms-1");

        try {
            gestor.procesarNotificaciones();
        } catch (RuntimeException tolerada) {
            // idem
        }

        verify(sms).enviarSMS(eq(TEL), anyString());
    }

    /**
     * [POSIBLE BUG] POST /notificaciones con "contactos": [] crea una notificación sin ningún medio. Como el estado
     * inicial es PENDIENTE, el cron la levanta, getSiguienteContactoAIntentar() lanza NoMasContactosException y
     * aparece el problema del test anterior. Se debería rechazar al crearla o marcarla FALLIDA.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Una notificación sin contactos no debería hacer explotar el cron")
    void notificacionSinContactos() {
        try {
            gestor.crearNotificacion(new ArrayList<>(), "Hola");
        } catch (RuntimeException rechazadaAlCrear) {
            return;   // rechazarla al crearla también es una solución válida
        }

        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> gestor.procesarNotificaciones());
    }
}
