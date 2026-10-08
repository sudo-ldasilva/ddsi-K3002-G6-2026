package com.ddsi.donaciones.broker;


public final class NombresRabbit {

    private NombresRabbit() { }

    public static String colaRutas(String instancia) {
        return "logistica.rutas.solicitar." + instancia + ".queue";
    }

    public static String routingKeyRutas(String instancia) {
        return "logistica.rutas.solicitar." + instancia;
    }

    public static String routingKeyProgreso(String instancia) {
        return "logistica.progreso.solicitar." + instancia;
    }
}
