package com.ddsi.incentivos.domain.Incentivos;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Completitud")
public class MisionCompletitud extends Mision {

    public MisionCompletitud() { super(); }

    public MisionCompletitud(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    // Cantidad de categorias distintas entre las donaciones persistidas del donante (que ya incluyen la nueva),
    // asi volver a evaluar una donacion ya contada no cambia el progreso.
    // Solo cuentan las donaciones hechas estando en esta mision: desde la ultima insignia obtenida (inclusive).
    @Override
    public int calcularProgreso(Donante donante, DonacionIndependiente donacion) {
        LocalDate fechaUltimaInsignia = donante.getInsignias().stream()
                .map(Insignia::getFechaCompletada)
                .max(Comparator.naturalOrder())
                .orElse(LocalDate.MIN);

        return (int) donante.getDonaciones().stream()
                .filter(d -> d.getFecha() != null && !d.getFecha().isBefore(fechaUltimaInsignia))
                .map(DonacionIndependiente::getCategoriaBien)
                .filter(Objects::nonNull)
                .distinct()
                .count();
    }
}
