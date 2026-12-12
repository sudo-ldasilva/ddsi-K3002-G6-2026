package com.ddsi.frontend.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Avance de la creación de usuarios (autenticación) que sigue a la importación de un CSV de donantes.
 * Es el segundo tramo de la importación: el primero (guardar los donantes) lo informa el servicio de donaciones.
 */
@Component
public class ProgresoUsuariosImportacion {

    public record Avance(int procesadas, int total, boolean finalizado) {}

    private record Registro(Avance avance, Instant actualizado) {}

    private static final Duration RETENCION = Duration.ofMinutes(10);

    private final Map<UUID, Registro> registros = new ConcurrentHashMap<>();

    public void iniciar(UUID id, int total) {
        if (id == null) return;
        limpiarVencidos();
        registros.put(id, new Registro(new Avance(0, Math.max(total, 0), false), Instant.now()));
    }

    public void actualizar(UUID id, int procesadas) {
        if (id == null) return;
        registros.computeIfPresent(id, (clave, r) -> new Registro(
                new Avance(Math.min(procesadas, r.avance().total()), r.avance().total(), false), Instant.now()));
    }

    public void finalizar(UUID id) {
        if (id == null) return;
        registros.computeIfPresent(id, (clave, r) -> new Registro(
                new Avance(r.avance().total(), r.avance().total(), true), Instant.now()));
    }

    public Optional<Avance> consultar(UUID id) {
        Registro registro = registros.get(id);
        return registro == null ? Optional.empty() : Optional.of(registro.avance());
    }

    private void limpiarVencidos() {
        Instant limite = Instant.now().minus(RETENCION);
        registros.entrySet().removeIf(e -> e.getValue().actualizado().isBefore(limite));
    }
}
