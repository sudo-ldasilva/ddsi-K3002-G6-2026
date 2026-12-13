package com.ddsi.logistica.domain.Rutas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Estado;

public class Ruta {
    @Id
    private UUID uuid;

    private List<Parada> paradas;

    @DBRef
    private Camion camion;

    private LocalDate fecha;

    /**
     * Lo que informó el chofer al volver al depósito: si el camión queda disponible para nuevas entregas.
     * Null mientras no lo informó.
     */
    private Boolean camionDisponibleAlFinalizar;

    public Ruta() { }

    public Ruta(List<Parada> paradas, Camion camion, LocalDate fecha) {
        this.uuid = UUID.randomUUID();
        this.paradas = paradas;
        this.camion = camion;
        this.fecha = fecha;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.uuid;
    }

    public List<Parada> getParadas() {
        return paradas;
    }

    public Camion getCamion() {
        return camion;
    }

    public Boolean getCamionDisponibleAlFinalizar() {
        return camionDisponibleAlFinalizar;
    }

    /** Dirección del depósito (de donde sale el camión, ya cargado). Null si no se puede determinar. */
    public Direccion inicio() {
        if (paradas == null) return null;
        return paradas.stream()
                .filter(p -> p.getEntregas() != null && !p.getEntregas().isEmpty())
                .map(p -> p.getEntregas().getFirst().getDireccionDeposito())
                .filter(java.util.Objects::nonNull)
                .findFirst().orElse(null);
    }

    private Direccion origen() {
        if (paradas == null || paradas.isEmpty() || paradas.getFirst().esDeposito()) return null;
        return inicio();
    }

    public String crearMapa() {
        ArrayList<Direccion> direcciones = new ArrayList<>();
        Direccion origen = origen();
        if (origen != null) direcciones.add(origen);
        paradas.stream().map(Parada::getDireccion).forEach(direcciones::add);

        return ArmadoDeMapa.generarLinkMapa(direcciones);
    }

    // ---------- Seguimiento del recorrido ----------

    /** La ruta arrancó si alguna entrega salió de PENDIENTE o si el chofer ya registró alguna parada. */
    public boolean iniciada() {
        if (paradas == null) return false;
        return paradas.stream().anyMatch(Parada::isVisitada)
                || paradas.stream()
                .filter(p -> p.getEntregas() != null)
                .flatMap(p -> p.getEntregas().stream())
                .anyMatch(e -> e.getEstado() != Estado.PENDIENTE);
    }

    /** Próxima parada a la que tiene que ir el camión (las paradas se visitan en orden). Null si ya terminó. */
    public Parada siguienteParada() {
        if (paradas == null) return null;
        return paradas.stream().filter(p -> !p.isVisitada()).findFirst().orElse(null);
    }

    /** Última parada a la que llegó el camión (su ubicación conocida). Null si todavía no visitó ninguna. */
    public Parada ultimaParadaVisitada() {
        if (paradas == null) return null;
        Parada ultima = null;
        for (Parada p : paradas) {
            if (p.isVisitada() && !p.isOmitida()) ultima = p;
        }
        return ultima;
    }

    /** Todas las paradas visitadas, incluida la última (el regreso al depósito). */
    public boolean finalizada() {
        return paradas != null && !paradas.isEmpty() && paradas.stream().allMatch(Parada::isVisitada);
    }

    public boolean disponibilidadInformada() {
        return camionDisponibleAlFinalizar != null;
    }

    public void informarDisponibilidadCamion(boolean disponible) {
        this.camionDisponibleAlFinalizar = disponible;
    }

    public String crearMapaSiguienteTramo() {
        Parada siguiente = this.siguienteParada();
        if (siguiente == null) return null;
        Parada origen = this.ultimaParadaVisitada();
        ArrayList<Direccion> tramo = new ArrayList<>();
        if (origen != null) tramo.add(origen.getDireccion());
        else if (origen() != null) tramo.add(origen());
        tramo.add(siguiente.getDireccion());
        return ArmadoDeMapa.generarLinkMapa(tramo);
    }
}