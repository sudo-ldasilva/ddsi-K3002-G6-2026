package com.ddsi.incentivos.domain.Incentivos;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table
public class Insignia {
    @Id
    UUID uuid;

    @Column
    private LocalDate fechaCompletada;

    @ManyToOne
    private Mision mision;

    public Insignia() { }
    public Insignia(LocalDate fechaCompletada, Mision mision) {
        this.uuid = UUID.randomUUID();
        this.fechaCompletada = fechaCompletada;
        this.mision = mision;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public LocalDate getFechaCompletada() {
        return fechaCompletada;
    }

    public Mision getMision() {
        return this.mision;
    }
}
