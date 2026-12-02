package com.ddsi.donaciones.service;

import java.util.List;
import java.util.UUID;
/*
 @param filasLeidas        filas de datos del archivo (sin el encabezado)
 @param nuevos             donantes que no estaban en la base
 @param actualizados       donantes cuyo email ya estaba en la base
 @param repetidosEnArchivo filas descartadas porque el mismo email aparece más abajo en el archivo (gana la última)
 @param errores            filas inválidas, con su número de línea
 @param donantes           donantes procesados (nuevos y actualizados); sirve para crear sus usuarios en autenticación
*/

public record ResultadoCarga(
        int filasLeidas,
        int nuevos,
        int actualizados,
        int repetidosEnArchivo,
        List<String> errores,
        List<DonanteCargado> donantes) {

    /** Donante que quedó en la base tras la carga. {@code id} es null si sólo se validó (no se guardó). */
    public record DonanteCargado(UUID id, String email, String nombre, boolean nuevo) {
    }

    public ResultadoCarga(int filasLeidas, int nuevos, int actualizados, int repetidosEnArchivo, List<String> errores) {
        this(filasLeidas, nuevos, actualizados, repetidosEnArchivo, errores, List.of());
    }
}
