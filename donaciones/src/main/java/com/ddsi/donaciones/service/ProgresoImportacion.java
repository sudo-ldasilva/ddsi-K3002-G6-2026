package com.ddsi.donaciones.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Guarda en memoria el avance de cada importación de CSV, identificada por el UUID que genera el
 * frontend. El POST que procesa el archivo actualiza el avance y el GET de progreso lo consulta
 * desde otra petición mientras el archivo todavía se está procesando.
 */
@Component
public class ProgresoImportacion {

    public enum Estado { EN_PROCESO, FINALIZADO, ERROR }

    public record Avance(int procesadas, int total, Estado estado) {}

    private record Registro(int procesadas, int total, Estado estado, Instant actualizado) {}

    private static final Duration RETENCION = Duration.ofMinutes(10);

    private final Map<UUID, Registro> registros = new ConcurrentHashMap<>();

    public void iniciar(UUID id, int total) {
        limpiarVencidos();
        registros.put(id, new Registro(0, Math.max(total, 0), Estado.EN_PROCESO, Instant.now()));
    }

    /**
     * Mientras el archivo se procesa el avance nunca llega al total: después del último donante todavía falta
     * confirmar la transacción (guardar todo en la base), y eso recién termina en {@link #finalizar}. Así la barra
     * no marca 100% mientras el servicio sigue trabajando.
     */
    public void actualizar(UUID id, int procesadas, int total) {
        registros.computeIfPresent(id, (clave, registro) -> {
            int totalNormalizado = Math.max(total, 0);
            int tope = Math.max(totalNormalizado - 1, 0);
            return new Registro(Math.min(Math.max(procesadas, 0), tope), totalNormalizado, Estado.EN_PROCESO, Instant.now());
        });
    }

    public void finalizar(UUID id) {
        registros.computeIfPresent(id, (clave, registro) -> new Registro(
                registro.total(), registro.total(), Estado.FINALIZADO, Instant.now()));
    }

    public void fallar(UUID id) {
        registros.computeIfPresent(id, (clave, registro) -> new Registro(
                registro.procesadas(), registro.total(), Estado.ERROR, Instant.now()));
    }

    public Avance consultar(UUID id) {
        Registro registro = registros.get(id);
        return registro == null
                ? new Avance(0, 0, Estado.ERROR)
                : new Avance(registro.procesadas(), registro.total(), registro.estado());
    }

    private void limpiarVencidos() {
        Instant limite = Instant.now().minus(RETENCION);
        registros.entrySet().removeIf(entrada -> entrada.getValue().actualizado().isBefore(limite));
    }
}
