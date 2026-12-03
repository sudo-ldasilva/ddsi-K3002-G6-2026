package com.ddsi.donaciones.metricas;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Métricas de negocio para Prometheus/Grafana.
 * Los gestores la usan con llamadas estáticas, así no hace falta cambiar sus constructores
 * (ni los builders de los tests). Si no hay registro (tests unitarios), las llamadas no hacen nada.
 */
@Component
public class MetricasNegocio {

    private static volatile MeterRegistry registro;

    public MetricasNegocio(MeterRegistry meterRegistry) {
        registro = meterRegistry;
        // Se registran en 0 al arrancar para que aparezcan en Grafana antes del primer evento
        meterRegistry.counter("donaciones.registradas");
    }

    /** donaciones_registradas_total */
    public static void donacionRegistrada() {
        contar(1, "donaciones.registradas");
    }

    private static void contar(double cantidad, String nombre, String... etiquetas) {
        MeterRegistry r = registro;
        if (r != null) {
            r.counter(nombre, etiquetas).increment(cantidad);
        }
    }
}
