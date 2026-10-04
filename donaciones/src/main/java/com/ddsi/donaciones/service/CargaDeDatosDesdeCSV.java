package com.ddsi.donaciones.service;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.errors.UnprocessableEntityException;

public class CargaDeDatosDesdeCSV implements CargaDeDatos {

    private final ValidadorDeDatos validador;

    public CargaDeDatosDesdeCSV() {
        this.validador = ValidadorDeDatos.conCriteriosPredeterminados();
    }

    public CargaDeDatosDesdeCSV(ValidadorDeDatos validador) {
        this.validador = validador;
    }

    @Override
    public List<Donante> cargarDonantes(List<Donante> donantesActuales, String origen){
        ArrayList<Map<String, String>> filas = leerCSV(origen);
        ArrayList<Donante> resultado = new ArrayList<>(donantesActuales);
        for (Map<String, String> fila : filas) {
            procesarFila(fila, resultado);
        }
        return resultado;
    }

    @Override
    public List<Donante> validarDatos(List<Donante> donantesActuales, String origen){
        ArrayList<Map<String, String>> filas = leerCSV(origen);
        ArrayList<Donante> candidatos = new ArrayList<>();

        for (Map<String, String> fila : filas) {
            Donante candidato = construirDonante(fila);
            if (candidato != null) {
                if (validador.existeElDonante(donantesActuales, candidato)) {
                    System.out.printf("[ValidadorDeDatos] Posible duplicado: %s%n",
                            fila.getOrDefault("Email", "(sin email)"));
                } else {
                    candidatos.add(candidato);
                }
            }
        }

        return candidatos;
    }

    private void procesarFila(Map<String, String> fila, ArrayList<Donante> donantesActuales){
        String email = fila.getOrDefault("Email", "").trim();
        Contacto contactoMail = new Contacto(email, "mail");

        Donante existente = donantesActuales.stream()
                .filter(d -> d.tieneContacto(contactoMail))
                .findFirst()
                .orElse(null);

        if (existente != null) {
            System.out.println("[CSV] Actualiza: " + existente.getMail());
            actualizarDonante(existente, fila);
        } else {
            Donante nuevo = construirDonante(fila);
            if (nuevo != null) {
                donantesActuales.add(nuevo);
            }
        }
    }

    private void actualizarDonante(Donante donante, Map<String, String> fila) {
        // No contemplamos que pueda cambiar de Tipo de donante (humano - juridico)

        String tipoDoc = fila.getOrDefault("TipoDoc", "").trim();
        String doc = fila.getOrDefault("Documento", "").trim();
        donante.setDocumento(new Documento(TipoDocumento.valueOf(tipoDoc), doc));

        String nombre = fila.getOrDefault("Nombre/Razón Social", "").trim();
        if (donante instanceof PersonaHumana) {
            ( (PersonaHumana) donante).setNombreYApellido(nombre);
        } else if (donante instanceof PersonaHumana) {
            ( (PersonaJuridica) donante).setRazonSocial(nombre);
        }

        String telefono = fila.getOrDefault("Teléfono", "").trim();
        if (!telefono.isEmpty()) {
            boolean yaEsta = donante.getMediosDeContacto().stream()
                    .filter(c -> "telefono".equalsIgnoreCase(c.getTipoContacto()))
                    .anyMatch(c -> c.getDireccion().equals(telefono));
            if (!yaEsta) {
                donante.agregarContacto(new Contacto(telefono, "telefono"));
            }
        }
    }

    private Donante construirDonante(Map<String, String> fila) {
        String tipoPersona = fila.getOrDefault("TipoPersona", "").trim().toUpperCase();
        String tipoDocStr  = fila.getOrDefault("TipoDoc", "").trim().toUpperCase();
        String nroDoc      = fila.getOrDefault("Documento", "").trim();
        String nombre      = fila.getOrDefault("Nombre/Razón Social", "").trim();
        String mail        = fila.getOrDefault("Email", "").trim();
        String telefono    = fila.getOrDefault("Teléfono", "").trim();

        TipoDocumento tipoDoc = parsearTipoDocumento(tipoDocStr);
        Documento documento   = new Documento(tipoDoc, nroDoc);

        Donante donante;

        switch (tipoPersona) {
            case "HUMANA" -> {
                donante = new PersonaHumana(
                        mail,
                        documento,
                        nombre,
                        18,
                        Genero.OTRO,
                        null,
                        null,
                        new ArrayList<>()
                );
            }
            case "JURIDICA" -> {
                donante = new PersonaJuridica(
                        mail,
                        documento,
                        nombre,
                        null,
                        null,
                        null,
                        new ArrayList<>()
                );
            }
            default -> {
                System.out.printf("[CargaCSV] Tipo de persona desconocido: '%s'%n", tipoPersona);
                return null;
            }
        }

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

    private ArrayList<Map<String, String>> leerCSV(String path) {
        ArrayList<Map<String, String>> filas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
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
        } catch (FileNotFoundException _) {
            throw new UnprocessableEntityException(); //TODO definir como resolver estas excepciones
        } catch (IOException _) {

        }

        return filas;
    }
}
