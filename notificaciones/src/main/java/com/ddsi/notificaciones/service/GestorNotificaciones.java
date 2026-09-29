package com.ddsi.notificaciones.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;
import com.ddsi.notificaciones.domain.Contacto;
import com.ddsi.notificaciones.errors.NotificacionStrategyNotFoundException;
import com.ddsi.notificaciones.repository.NotificacionesRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GestorNotificaciones {
    //spring boot considera a los services como singleton
    private final Map<TipoContacto, NotificadorStrategy> strategies;

    @Autowired
    private final NotificacionesRepository repository;

    private GestorNotificaciones(List<NotificadorStrategy> strategyLista, NotificacionesRepository repository) {
        this.strategies = strategyLista.stream().collect(Collectors.toMap(NotificadorStrategy::getTipo, e -> e));
        this.repository = repository;
    }

    public void procesarNotificacionPendiente(Notificacion notificacion) {
        ContactoDeNotificacion cn = notificacion.getSiguienteContactoAIntentar();
        NotificadorStrategy strategy = strategies.get(cn.getContacto().getTipoContacto());
        if (strategy == null) throw new NotificacionStrategyNotFoundException();
        strategy.enviarMensaje(notificacion, cn);
    }

    public void procesarNotificacionEnviada(Notificacion notificacion) {
        ContactoDeNotificacion cn = notificacion.getContactoEnviado();
        NotificadorStrategy strategy = strategies.get(cn.getContacto().getTipoContacto());
        if (strategy == null) throw new NotificacionStrategyNotFoundException();
        strategy.confirmarRecepcion(cn);
    }

    public void procesarNotificacion(Notificacion notificacion) {
        switch (notificacion.getEstado()) {
            case EstadoNotificacion.FALLIDA:
            case EstadoNotificacion.RECIBIDA:
                throw new RuntimeException();

            case EstadoNotificacion.PENDIENTE:
                this.procesarNotificacionPendiente(notificacion);
                break;

            case EstadoNotificacion.ENVIADA:
                this.procesarNotificacionEnviada(notificacion);
                break;
        }
    }

    public void procesarNotificaciones() {
        ArrayList<Notificacion> notificaciones = repository.getNotificacionesAProcesar();
        for (Notificacion notificacion : notificaciones) {
            notificacion.setEnProceso(true);
        }
        // TODO Volcar en la base de datos

        for (Notificacion notificacion : notificaciones) {
            procesarNotificacion(notificacion);
        }

        for (Notificacion notificacion : notificaciones) {
            notificacion.setEnProceso(false);
        }
        // TODO Volcar en la base de datos
    }

    public void crearNotificacion(ArrayList<Contacto> contactosDTO, String mensaje) {
        ArrayList<ContactoDeNotificacion> contactos =
            contactosDTO.stream()
                        .map(c ->
                            new ContactoDeNotificacion(
                                new Contacto(
                                    c.getTipoContacto(),
                                    c.getDireccion()
                                )
                            )
                        )
                        .collect(Collectors.toCollection(ArrayList::new));

        repository.agregarNotificacion(new Notificacion(
                mensaje,
                contactos
        ));
    }
}
