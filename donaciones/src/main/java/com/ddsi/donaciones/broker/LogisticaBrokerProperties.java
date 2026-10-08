package com.ddsi.donaciones.broker;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix = "servicios.logistica")
public class LogisticaBrokerProperties {

    private String exchange = "logistica.exchange";

    private List<String> instancias = new ArrayList<>();

    private int timeoutConfirmacionMs = 5000;

    private int timeoutProgresoMs = 10000;

    private String archivoRegistro = "./data/registro-instancias-logistica.txt";

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public List<String> getInstancias() {
        return instancias;
    }

    public void setInstancias(List<String> instancias) {
        this.instancias = instancias;
    }

    public int getTimeoutConfirmacionMs() {
        return timeoutConfirmacionMs;
    }

    public void setTimeoutConfirmacionMs(int timeoutConfirmacionMs) {
        this.timeoutConfirmacionMs = timeoutConfirmacionMs;
    }

    public int getTimeoutProgresoMs() {
        return timeoutProgresoMs;
    }

    public void setTimeoutProgresoMs(int timeoutProgresoMs) {
        this.timeoutProgresoMs = timeoutProgresoMs;
    }

    public String getArchivoRegistro() {
        return archivoRegistro;
    }

    public void setArchivoRegistro(String archivoRegistro) {
        this.archivoRegistro = archivoRegistro;
    }
}
