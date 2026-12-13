package com.ddsi.notificaciones.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ddsi.notificaciones.domain.EstadoNotificacion;
import com.ddsi.notificaciones.domain.Notificacion;
import com.ddsi.notificaciones.domain.TipoContacto;
import com.ddsi.notificaciones.domain.ContactoDeNotificacion;
import com.ddsi.notificaciones.domain.Contacto;
import com.ddsi.notificaciones.errors.NotificacionStrategyNotFoundException;
import com.ddsi.notificaciones.metricas.MetricasNegocio;
import com.ddsi.notificaciones.repository.NotificacionesRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        MetricasNegocio.notificacionProcesada(String.valueOf(cn.getContacto().getTipoContacto()), String.valueOf(cn.getEstado()));
    }

    public void procesarNotificacionEnviada(Notificacion notificacion) {
        ContactoDeNotificacion cn = notificacion.getContactoEnviado();
        NotificadorStrategy strategy = strategies.get(cn.getContacto().getTipoContacto());
        if (strategy == null) {
            cn.setEstado(EstadoNotificacion.FALLIDA);
            throw new NotificacionStrategyNotFoundException();
        }
        strategy.confirmarRecepcion(cn);
        // solo contar cuando el estado cambió a algo final, si no se cuenta en cada vuelta del cron
        if (cn.getEstado() == EstadoNotificacion.RECIBIDA || cn.getEstado() == EstadoNotificacion.FALLIDA) {
            MetricasNegocio.notificacionProcesada(
                    String.valueOf(cn.getContacto().getTipoContacto()),
                    String.valueOf(cn.getEstado()));
        }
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

        // System.out.println("COMIENZA PROCESAMIENTO");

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

        // System.out.println("TERMINA PROCESAMIENTO");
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
        if (contactosDTO == null || contactosDTO.isEmpty()) {
            throw new IllegalArgumentException("La notificación necesita al menos un contacto");
        }

        ArrayList<ContactoDeNotificacion> contactos =
                contactosDTO.stream()
                        .flatMap(c -> crearContactosNotificacion(c).stream())
                        .collect(Collectors.toCollection(ArrayList::new));

        repository.save(new Notificacion(
                mensaje,
                contactos
        ));
    }

    /** Elimina de las notificaciones históricas los contactos indicados (datos personales). */
    public void eliminarDatosContactos(Collection<String> direcciones) {
        if (direcciones == null || direcciones.isEmpty()) return;
        Set<String> aEliminar = new HashSet<>(direcciones);
        for (Notificacion notificacion : repository.findAll()) {
            ArrayList<ContactoDeNotificacion> contactos = notificacion.getContactos();
            if (contactos == null) continue;
            boolean eliminado = contactos.removeIf(c ->
                    c.getContacto() != null && aEliminar.contains(c.getContacto().getDireccion()));
            if (!eliminado) continue;
            if (contactos.isEmpty()) repository.delete(notificacion);
            else repository.save(notificacion);
        }
    }
}
