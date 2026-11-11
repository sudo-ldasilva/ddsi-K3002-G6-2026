package com.ddsi.notificaciones.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;
import com.ddsi.notificaciones.domain.Contacto;
import com.ddsi.notificaciones.errors.NotificacionNotFoundException;
import com.ddsi.notificaciones.errors.NotificacionStrategyNotFoundException;
import com.ddsi.notificaciones.repository.NotificacionesRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GestorNotificaciones {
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
        if (strategy == null) {
            cn.setEstado(EstadoNotificacion.FALLIDA);
            throw new NotificacionStrategyNotFoundException();
        }
        strategy.enviarMensaje(notificacion, cn);
    }

    public void procesarNotificacionEnviada(Notificacion notificacion) {
        ContactoDeNotificacion cn = notificacion.getContactoEnviado();
        NotificadorStrategy strategy = strategies.get(cn.getContacto().getTipoContacto());
        if (strategy == null) {
            cn.setEstado(EstadoNotificacion.FALLIDA);
            throw new NotificacionStrategyNotFoundException();
        }
        strategy.confirmarRecepcion(cn);
    }

    public void procesarNotificacion(Notificacion notificacion) {
        switch (notificacion.getEstado()) {
            case EstadoNotificacion.FALLIDA:
            case EstadoNotificacion.RECIBIDA:
                throw new RuntimeException();

            case EstadoNotificacion.PENDIENTE:
                // try {
                    this.procesarNotificacionPendiente(notificacion);
                // } catch (NoMasContactosException e) {
                // }
                break;

            case EstadoNotificacion.ENVIADA:
                // try {
                    this.procesarNotificacionEnviada(notificacion);
                // } catch (NoHayContactoEnviadoException e) {
                // }
                break;
        }
    }

    // Old
    // public ArrayList<Notificacion> getNotificacionesAProcesar() {
    //     ArrayList<Notificacion> notifs = notificaciones.stream()
    //                                                    .filter(n ->
    //                                                        !n.getEnProceso() && !(n.getEstado().equals(EstadoNotificacion.RECIBIDA) || n.getEstado().equals(EstadoNotificacion.FALLIDA))
    //                                                    )
    //                                                    .collect(Collectors.toCollection(ArrayList::new));
    //     for (Notificacion n : notifs) {
    //         System.out.println("Llega " + n.getMensaje() + " de tipo " + n.getSiguienteContactoAIntentar());
    //     }
    //     return notifs;
    // }
    public ArrayList<Notificacion> getNotificacionesAProcesar() {
        ArrayList<Notificacion> ns = repository.findByEnProcesoFalseAndEstadoNotIn(
            List.of(
                EstadoNotificacion.RECIBIDA,
                EstadoNotificacion.FALLIDA
            )
        );

        for (Notificacion n : ns) {
            System.out.println("Lee notificacion \"" + n.getMensaje() + "\" en estado " + n.getEstado().toString());
        }
        return ns;
    }

    public void procesarNotificaciones() {
        ArrayList<Notificacion> notificaciones = this.getNotificacionesAProcesar();
        for (Notificacion notificacion : notificaciones) {
            notificacion.setEnProceso(true);
        }
        repository.saveAll(notificaciones);

        System.out.println("COMIENZA PROCESAMIENTO");

        try {
            for (Notificacion notificacion : notificaciones) {
                try {
                    procesarNotificacion(notificacion);
                } catch (RuntimeException e) {
                    System.err.println("Error procesando notificación \"" + notificacion.getMensaje() + "\": " + e);
                }
            }
        } finally {
            for (Notificacion notificacion : notificaciones) {
                notificacion.actualizarEstado();
                notificacion.setEnProceso(false);
            }
            repository.saveAll(notificaciones);
        }

        System.out.println("TERMINA PROCESAMIENTO");
    }

    public ArrayList<ContactoDeNotificacion> crearContactosNotificacion(Contacto c) {
        ArrayList<ContactoDeNotificacion> contactos = new ArrayList<>();

        switch (c.getTipoContacto()) {
            case TipoContacto.TELEFONO:
                contactos.add(new ContactoDeNotificacion(new Contacto(TipoContacto.SMS, c.getDireccion())));
                contactos.add(new ContactoDeNotificacion(new Contacto(TipoContacto.WHATSAPP, c.getDireccion())));
                break;

            default:
                contactos.add(new ContactoDeNotificacion(c));
                break;
        }

        return contactos;
    }

    public void crearNotificacion(ArrayList<Contacto> contactosDTO, String mensaje) {
        crearNotificacion(contactosDTO, mensaje, null);
    }

    public void crearNotificacion(ArrayList<Contacto> contactosDTO, String mensaje, UUID destinatario) {
        if (contactosDTO == null || contactosDTO.isEmpty()) {
            throw new IllegalArgumentException("La notificación necesita al menos un contacto");
        }

        ArrayList<ContactoDeNotificacion> contactos =
            contactosDTO.stream()
                        .flatMap(c -> crearContactosNotificacion(c).stream())
                        .collect(Collectors.toCollection(ArrayList::new));

        repository.save(new Notificacion(
                mensaje,
                contactos,
                destinatario
        ));
    }

    public List<Notificacion> getNotificacionesDe(UUID destinatario) {
        return repository.findByDestinatarioOrderByFechaDesc(destinatario);
    }

    public void marcarLeida(UUID id) {
        Notificacion notificacion = repository.findById(id).orElseThrow(NotificacionNotFoundException::new);
        if (notificacion.isLeida()) return;
        notificacion.marcarLeida();
        repository.save(notificacion);
    }
}
