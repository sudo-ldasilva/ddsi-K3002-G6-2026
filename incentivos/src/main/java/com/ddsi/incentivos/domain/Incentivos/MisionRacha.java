package com.ddsi.incentivos.domain.Incentivos;

import java.time.YearMonth;
import java.util.Set;
import java.util.stream.Collectors;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Racha")
public class MisionRacha extends Mision {

    public MisionRacha() { super(); }

    public MisionRacha(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    // A diferencia del resto, la racha no se acumula sobre el progreso guardado:
    // se recalcula con todas las donaciones persistidas del donante (que ya incluyen la nueva),
    // contando meses consecutivos con al menos una donacion.
    // La racha se pierde recien cuando pasa un mes completo sin donar, asi que si todavia no se dono
    // en el mes actual se cuenta desde el anterior.
    @Override
    public int calcularProgreso(Donante donante, DonacionIndependiente donacion) {
        // TODO: Esto trae todas las donaciones de la base de datos para luego
        // filtrarlas localmente. Esto es muy ineficiente en los casos donde se tengan
        // muchas donaciones. Lo mejor sería que la base de datos haga el filtro del
        // "ultimo mes".
        Set<YearMonth> mesesConDonaciones = donante.getDonaciones().stream()
                .filter(d -> d.getFecha() != null)
                .map(d -> YearMonth.from(d.getFecha()))
                .collect(Collectors.toSet());

        YearMonth mes = YearMonth.now();
        if (!mesesConDonaciones.contains(mes)) mes = mes.minusMonths(1);

        int progreso = 0;
        while (progreso < this.getCantidadNecesaria() && mesesConDonaciones.contains(mes)) {
            progreso++;
            mes = mes.minusMonths(1);
        }
        return progreso;
    }
}
