package com.ddsi.notificaciones.domain;

public class ContactoDeNotificacion {

    private EstadoNotificacion estado;
    private Contacto contacto;
    private String idExternal;
    // TODO Guardar el indice de contacto de la lista de Notificacion ya que en la persistencia se pierde

    public ContactoDeNotificacion(Contacto contacto) {
        this.contacto = contacto;
        estado = EstadoNotificacion.PENDIENTE;
        this.idExternal = null;
    }

    public void setEstado(EstadoNotificacion estado) {
        this.estado = estado;
    }

    public EstadoNotificacion getEstado() {
        return this.estado;
    }

    public Contacto getContacto() {
        return this.contacto;
    }

    public void setIdExternal(String id) {
        if (this.idExternal != null) throw new RuntimeException();
        this.idExternal = id;
    }

    public String getIdExternal() {
        return this.idExternal;
    }
}
