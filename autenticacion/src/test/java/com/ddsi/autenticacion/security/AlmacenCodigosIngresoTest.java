package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.dto.CanjeIngresoDTO;
import com.ddsi.autenticacion.dto.SesionResponseDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlmacenCodigosIngresoTest {

    private final AlmacenCodigosIngreso almacen = new AlmacenCodigosIngreso();

    private static CanjeIngresoDTO ingreso() {
        return new CanjeIngresoDTO(new SesionResponseDTO("token", "Bearer", null, "id", "a@b.com", "Ana", null, null),
                "DONATRACK_AUTH_SESSION=abc");
    }

    @Test
    void elCodigoSeCanjeUnaSolaVez() {
        CanjeIngresoDTO ingreso = ingreso();
        String codigo = almacen.emitir(ingreso);

        assertEquals(ingreso, almacen.canjear(codigo).orElseThrow());
        assertTrue(almacen.canjear(codigo).isEmpty());
    }

    @Test
    void unCodigoDesconocidoONuloNoCanjea() {
        assertTrue(almacen.canjear("inventado").isEmpty());
        assertTrue(almacen.canjear(null).isEmpty());
    }

    @Test
    void cadaIngresoRecibeUnCodigoDistinto() {
        assertNotEquals(almacen.emitir(ingreso()), almacen.emitir(ingreso()));
    }
}
