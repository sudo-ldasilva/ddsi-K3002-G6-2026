package com.ddsi.donaciones.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.repository.DonanteJdbcRepository;

@Service
public class CargaDeDatosDesdeCSV implements CargaDeDatos {

    private final DonanteJdbcRepository repository;

    public CargaDeDatosDesdeCSV(DonanteJdbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public ResultadoCarga cargarDonantes(String origen) {
        return procesar(origen, true);
    }

    @Override
    public ResultadoCarga validarDatos(String origen) {
        return procesar(origen, false);
    }

    private ResultadoCarga procesar(String origen, boolean persistir) {
        List<Map<String, String>> filas = leerCSV(origen);

        // Un mismo email puede venir varias veces en el archivo: se queda la última fila.
        Map<String, Donante> porEmail = new LinkedHashMap<>();
        List<String> errores = new ArrayList<>();
        int repetidos = 0;
        int nroLinea = 1; // la línea 1 es el encabezado

        for (Map<String, String> fila : filas) {
            nroLinea++;
            try {
                Donante donante = construirDonante(fila);
                if (porEmail.put(donante.getMail(), donante) != null) {
                    repetidos++;
                }
            } catch (RuntimeException e) {
                errores.add("Línea " + nroLinea + ": "
                        + (e.getMessage() != null ? e.getMessage() : "datos inválidos"));
            }
        }

        Set<String> existentes = repository.emailsExistentes();
        int actualizados = (int) porEmail.keySet().stream().filter(existentes::contains).count();
        int nuevos = porEmail.size() - actualizados;

        if (persistir && !porEmail.isEmpty()) {
            repository.guardarTodos(porEmail.values());
        }

        return new ResultadoCarga(filas.size(), nuevos, actualizados, repetidos, errores);
    }

    private Donante construirDonante(Map<String, String> fila) {
        String tipoPersona = fila.getOrDefault("TipoPersona", "").trim().toUpperCase();
        String tipoDocStr  = fila.getOrDefault("TipoDoc", "").trim().toUpperCase();
        String nroDoc      = fila.getOrDefault("Documento", "").trim();
        String nombre      = fila.getOrDefault("Nombre/Razón Social", "").trim();
        String mail        = fila.getOrDefault("Email", "").trim().toLowerCase();
        String telefono    = fila.getOrDefault("Teléfono", "").trim();

        if (mail.isEmpty()) throw new IllegalArgumentException("falta el Email");
        if (nroDoc.isEmpty()) throw new IllegalArgumentException("falta el Documento");
        if (nombre.isEmpty()) throw new IllegalArgumentException("falta el Nombre/Razón Social");

        Documento documento = new Documento(parsearTipoDocumento(tipoDocStr), nroDoc);

        Donante donante = switch (tipoPersona) {
            case "HUMANA" -> new PersonaHumana(mail, documento, nombre, 18, Genero.OTRO,
                    null, null, new ArrayList<>());
            case "JURIDICA" -> new PersonaJuridica(mail, documento, nombre,
                    null, null, null, new ArrayList<>());
            default -> throw new IllegalArgumentException("tipo de persona desconocido: '" + tipoPersona + "'");
        };

        if (!telefono.isEmpty()) donante.agregarContacto(new Contacto(telefono, "telefono"));

        return donante;
    }

    private TipoDocumento parsearTipoDocumento(String valor) {
        try {
            return TipoDocumento.valueOf(valor);
        } catch (IllegalArgumentException e) {
            return TipoDocumento.OTRO;
        }
    }

    private List<Map<String, String>> leerCSV(String path) {
        List<Map<String, String>> filas = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            String headerLine = br.readLine();
            if (headerLine == null) throw new UnprocessableEntityException("El archivo CSV está vacío: " + path);

            headerLine = headerLine.replace("\uFEFF", ""); // eliminar BOM UTF-8

            String delimitador = headerLine.contains(";") ? ";" : ",";
            String[] headers   = headerLine.split(delimitador, -1);

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] valores = linea.split(delimitador, -1);
                Map<String, String> fila = new HashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    fila.put(headers[i].trim(), i < valores.length ? valores[i].trim() : "");
                }
                filas.add(fila);
            }
        } catch (NoSuchFileException e) {
            throw new UnprocessableEntityException("No se encontró el archivo: " + path); //TODO definir como resolver estas excepciones
        } catch (IOException e) {
            throw new UncheckedIOException("Error leyendo el CSV: " + path, e);
        }

        return filas;
    }
}
