package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.dto.CanjeIngresoDTO;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarda en memoria, por poco tiempo, la sesión de un ingreso recién completado y la entrega una sola vez
 * a quien presente el código. Reemplaza el uso de cookies entre servicios (que no se comparten entre
 * subdominios de onrender.com).
 * <p>
 * Es un almacén local: si el servicio corre con más de una instancia hay que reemplazarlo por uno compartido (Redis).
 */
@Component
public class AlmacenCodigosIngreso {

    private static final Duration VIDA = Duration.ofSeconds(60);

    private record Entrada(CanjeIngresoDTO ingreso, Instant vence) { }

    private final SecureRandom azar = new SecureRandom();
    private final Map<String, Entrada> codigos = new ConcurrentHashMap<>();

    public String emitir(CanjeIngresoDTO ingreso) {
        purgarVencidos();
        byte[] bytes = new byte[32];
        azar.nextBytes(bytes);
        String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        codigos.put(codigo, new Entrada(ingreso, Instant.now().plus(VIDA)));
        return codigo;
    }

    /** Devuelve la sesión y descarta el código (un solo uso). */
    public Optional<CanjeIngresoDTO> canjear(String codigo) {
        if (codigo == null) return Optional.empty();
        Entrada entrada = codigos.remove(codigo);
        if (entrada == null || Instant.now().isAfter(entrada.vence())) return Optional.empty();
        return Optional.of(entrada.ingreso());
    }

    private void purgarVencidos() {
        Instant ahora = Instant.now();
        codigos.values().removeIf(e -> ahora.isAfter(e.vence()));
    }
}
