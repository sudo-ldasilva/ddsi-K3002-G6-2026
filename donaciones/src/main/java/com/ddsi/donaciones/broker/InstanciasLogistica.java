package com.ddsi.donaciones.broker;

import com.ddsi.donaciones.errors.LogisticaNoDisponibleException;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class InstanciasLogistica {

    private final RabbitAdmin admin;
    private final CopyOnWriteArrayList<String> instancias = new CopyOnWriteArrayList<>();

    public InstanciasLogistica(RabbitAdmin admin, LogisticaBrokerProperties props) {
        this.admin = admin;
        props.getInstancias().stream()
                .map(String::trim)
                .filter(nombre -> !nombre.isEmpty())
                .forEach(this::agregar);

        System.out.println("[broker-logistica] Instancias de logística, en orden de preferencia: " + instancias);
    }

    public List<String> todas() {
        return List.copyOf(instancias);
    }

    public boolean existe(String instancia) {
        return instancias.contains(instancia);
    }

    public boolean agregar(String instancia) {
        return instancias.addIfAbsent(instancia);
    }

    public boolean quitar(String instancia) {
        return instancias.remove(instancia);
    }

    public boolean estaEncendida(String instancia) {
        try {
            QueueInformation cola = admin.getQueueInfo(NombresRabbit.colaRutas(instancia));
            return cola != null && cola.getConsumerCount() > 0;
        } catch (AmqpException e) {
            throw new LogisticaNoDisponibleException("No se pudo consultar a RabbitMQ: " + e.getMessage(), e);
        }
    }
}
