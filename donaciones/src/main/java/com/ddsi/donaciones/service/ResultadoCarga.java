package com.ddsi.donaciones.service;

import java.util.List;
/*
 @param filasLeidas        filas de datos del archivo (sin el encabezado)
 @param nuevos             donantes que no estaban en la base
 @param actualizados       donantes cuyo email ya estaba en la base
 @param repetidosEnArchivo filas descartadas porque el mismo email aparece más abajo en el archivo (gana la última)
 @param errores            filas inválidas, con su número de línea
*/

public record ResultadoCarga(
        int filasLeidas,
        int nuevos,
        int actualizados,
        int repetidosEnArchivo,
        List<String> errores) {
}
