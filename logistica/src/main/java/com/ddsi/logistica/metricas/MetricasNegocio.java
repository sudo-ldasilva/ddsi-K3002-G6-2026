package com.ddsi.logistica.metricas;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MetricasNegocio {

    private static volatile MeterRegistry registro;

    public MetricasNegocio(MeterRegistry meterRegistry) {
        registro = meterRegistry;
        // Se registran en 0 al arrancar para que aparezcan en Grafana antes del primer evento
        meterRegistry.counter("rutas.generadas");
        meterRegistry.counter("entregas", "estado", "ENTREGADA");
        meterRegistry.counter("entregas", "estado", "NO_RECIBIDA");
    }

    /** rutas_generadas_total */
    public static void rutasGeneradas(int cantidad) {
        contar(cantidad, "rutas.generadas");
    }

    /** entregas_total{estado="ENTREGADA"|"NO_RECIBIDA"} */
    public static void entregaFinalizada(String estado) {
        contar(1, "entregas", "estado", estado);
    }

    private static void contar(double cantidad, String nombre, String... etiquetas) {
        MeterRegistry r = registro;
        if (r != null) {
            r.counter(nombre, etiquetas).increment(cantidad);
        }
    }
}
