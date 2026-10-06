package com.ddsi.donaciones.broker;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix = "servicios.logistica")
public class LogisticaBrokerProperties {

    private int timeoutConexionMs = 3000;

    private int timeoutConfirmacionMs = 5000;

    private String exchange = "logistica.exchange";

    private String routingKey = "logistica.rutas.solicitar";

    private String notificacionesExchange = "logistica.notificaciones.exchange";

    private String notificacionesQueue = "donaciones.notificaciones-logistica.queue";

    private String notificacionesRoutingKey = "logistica.notificaciones.#";

    private List<Broker> brokers = new ArrayList<>();

    public String getNotificacionesExchange() {
        return notificacionesExchange;
    }

    public void setNotificacionesExchange(String notificacionesExchange) {
        this.notificacionesExchange = notificacionesExchange;
    }

    public String getNotificacionesQueue() {
        return notificacionesQueue;
    }

    public void setNotificacionesQueue(String notificacionesQueue) {
        this.notificacionesQueue = notificacionesQueue;
    }

    public String getNotificacionesRoutingKey() {
        return notificacionesRoutingKey;
    }

    public void setNotificacionesRoutingKey(String notificacionesRoutingKey) {
        this.notificacionesRoutingKey = notificacionesRoutingKey;
    }

    public int getTimeoutConexionMs() {
        return timeoutConexionMs;
    }

    public void setTimeoutConexionMs(int timeoutConexionMs) {
        this.timeoutConexionMs = timeoutConexionMs;
    }

    public int getTimeoutConfirmacionMs() {
        return timeoutConfirmacionMs;
    }

    public void setTimeoutConfirmacionMs(int timeoutConfirmacionMs) {
        this.timeoutConfirmacionMs = timeoutConfirmacionMs;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public String getRoutingKey() {
        return routingKey;
    }

    public void setRoutingKey(String routingKey) {
        this.routingKey = routingKey;
    }

    public List<Broker> getBrokers() {
        return brokers;
    }

    public void setBrokers(List<Broker> brokers) {
        this.brokers = brokers;
    }

    // TODO checkear si guardamos todos los datos
    public static class Broker {
        private String nombre;
        private String host;
        private int port = 5672;
        private String username = "guest";
        private String password = "guest";
        private String virtualHost = "/";
        private String exchange;
        private String routingKey;

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getVirtualHost() {
            return virtualHost;
        }

        public void setVirtualHost(String virtualHost) {
            this.virtualHost = virtualHost;
        }

        public String getExchange() {
            return exchange;
        }

        public void setExchange(String exchange) {
            this.exchange = exchange;
        }

        public String getRoutingKey() {
            return routingKey;
        }

        public void setRoutingKey(String routingKey) {
            this.routingKey = routingKey;
        }
    }
}
