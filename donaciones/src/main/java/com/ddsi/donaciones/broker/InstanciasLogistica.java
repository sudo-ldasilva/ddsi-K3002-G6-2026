package com.ddsi.donaciones.broker;

import com.ddsi.donaciones.errors.LogisticaNoDisponibleException;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class InstanciasLogistica {

    private final RabbitAdmin admin;
    private final List<String> instancias;

    public InstanciasLogistica(RabbitAdmin admin, LogisticaBrokerProperties props) {
        this.admin = admin;
        this.instancias = props.getInstancias().stream()
                .map(String::trim)
                .filter(nombre -> !nombre.isEmpty())
                .toList();

        if (this.instancias.isEmpty()) {
            System.out.println("[broker-logistica] No hay instancias de logística configuradas (servicios.logistica.instancias)");
        } else {
            System.out.println("[broker-logistica] Instancias de logística, en orden de preferencia: " + this.instancias);
        }
    }

    public List<String> todas() {
        return instancias;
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
