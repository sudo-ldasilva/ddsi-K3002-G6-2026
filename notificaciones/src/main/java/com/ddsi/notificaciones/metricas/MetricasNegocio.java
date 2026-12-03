package com.ddsi.notificaciones.metricas;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MetricasNegocio {

    private static volatile MeterRegistry registro;

    public MetricasNegocio(MeterRegistry meterRegistry) {
        registro = meterRegistry;
        // Se registran en 0 al arrancar para que aparezcan en Grafana antes del primer evento
        for (String canal : new String[] {"MAIL", "WHATSAPP", "SMS", "TELEFONO"}) {
            meterRegistry.counter("notificaciones.enviadas", "canal", canal, "resultado", "ENVIADA");
            meterRegistry.counter("notificaciones.enviadas", "canal", canal, "resultado", "FALLIDA");
        }
    }

    /** notificaciones_enviadas_total{canal="MAIL|WHATSAPP|SMS",resultado="ENVIADA|FALLIDA"} */
    public static void notificacionProcesada(String canal, String resultado) {
        contar(1, "notificaciones.enviadas", "canal", canal, "resultado", resultado);
    }

    private static void contar(double cantidad, String nombre, String... etiquetas) {
        MeterRegistry r = registro;
        if (r != null) {
            r.counter(nombre, etiquetas).increment(cantidad);
        }
    }
}
