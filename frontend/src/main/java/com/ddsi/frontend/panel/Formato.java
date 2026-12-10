package com.ddsi.frontend.panel;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formato {

    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("es-AR"));

    private Formato() {
    }

    public static String formatear(LocalDate fecha) {
        return fecha == null ? null : FECHA_CORTA.format(fecha).replace(".", "");
    }
}
