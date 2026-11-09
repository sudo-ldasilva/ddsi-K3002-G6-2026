package com.ddsi.autenticacion.domain;

import com.ddsi.autenticacion.errors.IngresoRechazadoException;
import com.ddsi.autenticacion.errors.UnprocessableEntityException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    private static DatosIdentidadKeycloak datos(String sub, String email, boolean verificado, String proveedor) {
        return new DatosIdentidadKeycloak(sub, email, verificado, proveedor, "Ana Pérez");
    }

    @Test
    void elPrimerIngresoVinculaLaCuentaDeKeycloak() {
        Usuario usuario = new Usuario("Ana@Gmail.com ", null, Set.of(Rol.DONANTE), null);

        usuario.registrarIngreso(datos("kc-1", "ana@gmail.com", true, "google"));

        assertEquals("ana@gmail.com", usuario.getEmail());
        assertEquals("kc-1", usuario.getKeycloakId());
        assertEquals("Ana Pérez", usuario.getNombre());
        assertNotNull(usuario.getUltimoIngreso());
    }

    @Test
    void otraCuentaDeKeycloakConElMismoEmailEsRechazada() {
        Usuario usuario = new Usuario("ana@gmail.com", "Ana", Set.of(Rol.DONANTE), null);
        usuario.registrarIngreso(datos("kc-1", "ana@gmail.com", true, "google"));

        IngresoRechazadoException e = assertThrows(IngresoRechazadoException.class,
                () -> usuario.registrarIngreso(datos("kc-2", "ana@gmail.com", true, "google")));
        assertEquals(MotivoRechazo.IDENTIDAD_NO_COINCIDE, e.getMotivo());
    }

    @Test
    void unUsuarioDeshabilitadoNoPuedeIngresar() {
        Usuario usuario = new Usuario("ana@gmail.com", "Ana", Set.of(Rol.DONANTE), null);
        usuario.deshabilitar();

        IngresoRechazadoException e = assertThrows(IngresoRechazadoException.class,
                () -> usuario.registrarIngreso(datos("kc-1", "ana@gmail.com", true, "google")));
        assertEquals(MotivoRechazo.USUARIO_DESHABILITADO, e.getMotivo());
    }

    @Test
    void cambiarElEmailDesvinculaLaCuentaDeKeycloak() {
        Usuario usuario = new Usuario("ana@gmail.com", "Ana", Set.of(Rol.DONANTE), null);
        usuario.registrarIngreso(datos("kc-1", "ana@gmail.com", true, "google"));

        usuario.actualizar("ana.perez@gmail.com", "Ana", Set.of(Rol.DONANTE), null);

        assertNull(usuario.getKeycloakId());
    }

    @Test
    void unUsuarioSinRolesEsInvalido() {
        assertThrows(UnprocessableEntityException.class,
                () -> new Usuario("ana@gmail.com", "Ana", Set.of(), null));
    }

    @Test
    void soloSeAceptanEmailsVerificadosDeGoogle() {
        assertEquals(MotivoRechazo.EMAIL_NO_VERIFICADO, assertThrows(IngresoRechazadoException.class,
                () -> datos("kc-1", "ana@gmail.com", false, "google").validar("google")).getMotivo());
        assertEquals(MotivoRechazo.PROVEEDOR_NO_PERMITIDO, assertThrows(IngresoRechazadoException.class,
                () -> datos("kc-1", "ana@gmail.com", true, null).validar("google")).getMotivo());
        assertDoesNotThrow(() -> datos("kc-1", "ana@gmail.com", true, "google").validar("google"));
    }
}
