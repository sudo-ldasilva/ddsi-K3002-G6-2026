package com.ddsi.incentivos.domain.Incentivos;

import java.time.YearMonth;
import java.util.Set;
import java.util.stream.Collectors;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import com.ddsi.incentivos.repository.DonacionRepository;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

@Entity
@DiscriminatorValue("Racha")
public class MisionRacha extends Mision {

    @Transient
    private DonacionRepository donacionRepository;

    public MisionRacha() {
        super();
    }

    public MisionRacha(String nombre, int cantidadNecesaria, String unidadDeMedida, DonacionRepository donacionRepository) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
        this.donacionRepository = donacionRepository;
    }

    // A diferencia del resto, la racha no se acumula sobre el progreso guardado:
    // se recalcula con todas las donaciones persistidas del donante (que ya incluyen la nueva),
    // contando meses consecutivos con al menos una donacion.
    // La racha se pierde recien cuando pasa un mes completo sin donar, asi que si todavia no se dono
    // en el mes actual se cuenta desde el anterior.
    @Override
    public int calcularProgreso(Donante donante, DonacionIndependiente donacion) {
        Set<YearMonth> mesesConDonaciones = donacionRepository.obtenerMesesConDonaciones(donante.getUuid())
                .stream().map(r -> YearMonth.of(((Number) r[0]).intValue(), ((Number) r[1]).intValue()))
                .collect(Collectors.toSet());

        YearMonth mes = YearMonth.now();
        if (!mesesConDonaciones.contains(mes)) mes = mes.minusMonths(1);

        int progreso = 0;
        while (progreso < this.cantidadNecesaria && mesesConDonaciones.contains(mes)) {
            progreso++;
            mes = mes.minusMonths(1);
        }
        return progreso;
    }

    public void setDonacionRepository(DonacionRepository donacionRepository) {
        this.donacionRepository = donacionRepository;
    }
}
