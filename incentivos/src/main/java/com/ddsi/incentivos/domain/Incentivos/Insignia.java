package com.ddsi.incentivos.domain.Incentivos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table
public class Insignia {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID uuid;

    @Column
    private LocalDate fechaCompletada;

    @ManyToOne
    @JoinColumn(name = "id_mision")
    private Mision mision;

    public Insignia() { }
    public Insignia(LocalDate fechaCompletada, Mision mision) {
        this.fechaCompletada = fechaCompletada;
        this.mision = mision;
    }

    @JsonProperty("uuid")
    public UUID getUUID() {
        return this.uuid;
    }

    public LocalDate getFechaCompletada() {
        return fechaCompletada;
    }

    public Mision getMision() {
        return this.mision;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setFechaCompletada(LocalDate fechaCompletada) {
        this.fechaCompletada = fechaCompletada;
    }

    public void setMision(Mision mision) {
        this.mision = mision;
    }
}
