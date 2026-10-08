package com.ddsi.logistica.domain.Rutas;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table
public class Ruta {
    @Id
    private UUID uuid;

    @OneToMany(mappedBy = "ruta", cascade = CascadeType.ALL)
    private List<Parada> paradas;

    @ManyToOne
    private Camion camion;

    // TODO
    // Implementar
    // - tiempoInicio
    // - tiempoFin
    // - kilometros
    // - minutosDuracion

    public Ruta() { }

    public Ruta(List<Parada> paradas, Camion camion) {
        this.uuid = UUID.randomUUID();
        this.paradas = paradas;
        this.camion = camion;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public List<Parada> getParadas() {
        return paradas;
    }

    public Camion getCamion() {
        return camion;
    }
    public Direccion inicio(){
        if (paradas.isEmpty()) {return null;}
        return paradas.getFirst().getEntregas().getFirst().getDireccionDeposito();
    }
    public String crearMapa(ArmadoDeMapaStrategy algoritmo) {
        List<String> direcciones = paradas.stream()
                .sorted((p1, p2) -> Integer.compare(p1.getNroOrden(), p2.getNroOrden()))
                .map(Parada::getDireccion)
                .map(Direccion::getDireccion)
                .toList();

        return algoritmo.generarLinkMapa(new ArrayList<>(direcciones));
    }
}
